package com.example.library7.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library7.common.BizException;
import com.example.library7.common.LibraryConstants;
import com.example.library7.common.LoginUser;
import com.example.library7.entity.Book;
import com.example.library7.entity.BorrowRecord;
import com.example.library7.entity.Reader;
import com.example.library7.mapper.BookMapper;
import com.example.library7.mapper.BorrowRecordMapper;
import com.example.library7.mapper.ReaderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 借阅业务：借阅、归还、续借与逾期处理。
 * 库存增减与借阅记录写入处于同一事务，任何一步失败都会整体回滚。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@Service
public class BorrowService {

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookMapper bookMapper;
    private final ReaderMapper readerMapper;

    public BorrowService(BorrowRecordMapper borrowRecordMapper, BookMapper bookMapper,
                         ReaderMapper readerMapper) {
        this.borrowRecordMapper = borrowRecordMapper;
        this.bookMapper = bookMapper;
        this.readerMapper = readerMapper;
    }

    /**
     * 借阅图书：校验账号、图书状态、借阅上限、重复借阅与逾期记录，再原子扣减库存。
     *
     * @param user   当前读者
     * @param bookId 图书 ID
     * @return 新建的借阅记录
     * @throws BizException 400/403/404/409 业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord borrow(LoginUser user, Long bookId) {
        Reader reader = readerMapper.selectById(user.getId());
        if (reader == null || reader.getStatus() == null || reader.getStatus() != 1) {
            throw new BizException(403, "读者账号状态异常，无法借阅");
        }

        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BizException(404, "图书不存在");
        }
        if (!Integer.valueOf(LibraryConstants.BOOK_ON_SHELF).equals(book.getStatus())) {
            throw new BizException(409, "该图书已下架，暂不可借阅");
        }

        Long activeCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, user.getId())
                .eq(BorrowRecord::getStatus, LibraryConstants.BORROW_STATUS_BORROWED));
        if (activeCount >= LibraryConstants.MAX_BORROW_COUNT) {
            throw new BizException(409, "最多同时借阅 " + LibraryConstants.MAX_BORROW_COUNT + " 本图书");
        }

        Long duplicate = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, user.getId())
                .eq(BorrowRecord::getBookId, bookId)
                .eq(BorrowRecord::getStatus, LibraryConstants.BORROW_STATUS_BORROWED));
        if (duplicate > 0) {
            throw new BizException(409, "您已借阅该书且尚未归还");
        }

        Long overdue = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, user.getId())
                .eq(BorrowRecord::getStatus, LibraryConstants.BORROW_STATUS_BORROWED)
                .lt(BorrowRecord::getDueDate, LocalDate.now()));
        if (overdue > 0) {
            throw new BizException(409, "您存在逾期未还图书，请先归还后再借阅");
        }

        // 带条件的原子更新可防止并发请求把库存扣成负数
        int updated = bookMapper.decreaseAvailable(bookId);
        if (updated == 0) {
            throw new BizException(409, "该图书暂无可借库存");
        }

        BorrowRecord record = new BorrowRecord();
        record.setReaderId(user.getId());
        record.setBookId(bookId);
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(LibraryConstants.BORROW_DAYS));
        record.setStatus(LibraryConstants.BORROW_STATUS_BORROWED);
        record.setRenewCount(0);
        borrowRecordMapper.insert(record);
        return borrowRecordMapper.selectById(record.getId());
    }

    /**
     * 归还图书：更新借阅记录并回补库存，两步处于同一事务。
     *
     * @param user     当前用户（读者本人或管理员）
     * @param recordId 借阅记录 ID
     * @return 归还后的记录
     * @throws BizException 记录不存在、已归还或越权时抛出
     */
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord returnBook(LoginUser user, Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException(404, "借阅记录不存在");
        }
        if (!LibraryConstants.BORROW_STATUS_BORROWED.equals(record.getStatus())) {
            throw new BizException(409, "该记录已归还，无需重复操作");
        }
        if (!user.isAdmin() && !record.getReaderId().equals(user.getId())) {
            throw new BizException(403, "只能归还自己的借阅记录");
        }

        record.setStatus(LibraryConstants.BORROW_STATUS_RETURNED);
        record.setReturnDate(LocalDate.now());
        borrowRecordMapper.updateById(record);
        bookMapper.increaseAvailable(record.getBookId());
        return borrowRecordMapper.selectById(recordId);
    }

    /**
     * 续借：仅借阅中、未逾期且未超过最大续借次数的记录可续借。
     *
     * @param user     当前用户
     * @param recordId 借阅记录 ID
     * @return 续借后的记录
     * @throws BizException 记录不存在、已归还、越权、逾期或次数超限时抛出
     */
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord renew(LoginUser user, Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException(404, "借阅记录不存在");
        }
        if (!LibraryConstants.BORROW_STATUS_BORROWED.equals(record.getStatus())) {
            throw new BizException(409, "已归还的记录不能续借");
        }
        if (!user.isAdmin() && !record.getReaderId().equals(user.getId())) {
            throw new BizException(403, "只能续借自己的借阅记录");
        }
        if (record.getDueDate().isBefore(LocalDate.now())) {
            throw new BizException(409, "图书已逾期，不能续借，请先归还");
        }
        if (record.getRenewCount() >= LibraryConstants.MAX_RENEW_COUNT) {
            throw new BizException(409, "已达到最大续借次数（" + LibraryConstants.MAX_RENEW_COUNT + " 次）");
        }

        record.setDueDate(record.getDueDate().plusDays(LibraryConstants.RENEW_DAYS));
        record.setRenewCount(record.getRenewCount() + 1);
        record.setLastRenewTime(LocalDateTime.now());
        borrowRecordMapper.updateById(record);
        return borrowRecordMapper.selectById(recordId);
    }

    public List<BorrowRecord> myRecords(Long readerId) {
        return borrowRecordMapper.selectByReader(readerId);
    }

    public List<BorrowRecord> allRecords(String keyword) {
        return borrowRecordMapper.selectAllWithDetail(keyword);
    }

    /**
     * 查询全部逾期未还记录。
     *
     * @param keyword 可选关键字
     * @return 逾期记录
     */
    public List<BorrowRecord> overdueRecords(String keyword) {
        return borrowRecordMapper.selectOverdueWithDetail(keyword);
    }
}
