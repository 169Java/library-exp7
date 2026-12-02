package com.example.library7.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library7.common.BizException;
import com.example.library7.common.LibraryConstants;
import com.example.library7.common.PageResult;
import com.example.library7.dto.BookQueryRequest;
import com.example.library7.dto.BookSaveRequest;
import com.example.library7.entity.Book;
import com.example.library7.entity.BorrowRecord;
import com.example.library7.mapper.BookMapper;
import com.example.library7.mapper.BorrowRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书业务：多条件分页检索、上架、下架、编辑与逻辑删除。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@Service
public class BookService {

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public BookService(BookMapper bookMapper, BorrowRecordMapper borrowRecordMapper) {
        this.bookMapper = bookMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    /**
     * 多条件分页查询图书。
     *
     * @param query       书名、作者、ISBN、分类、状态与分页参数
     * @param onlyOnShelf true 表示读者端只查询上架图书
     * @return 分页结果
     */
    public PageResult<Book> page(BookQueryRequest query, boolean onlyOnShelf) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getTitle())) {
            wrapper.like(Book::getTitle, query.getTitle().trim());
        }
        if (StringUtils.hasText(query.getAuthor())) {
            wrapper.like(Book::getAuthor, query.getAuthor().trim());
        }
        if (StringUtils.hasText(query.getIsbn())) {
            wrapper.like(Book::getIsbn, query.getIsbn().trim());
        }
        if (StringUtils.hasText(query.getCategory())) {
            wrapper.like(Book::getCategory, query.getCategory().trim());
        }
        // 读者端固定只看上架图书；管理端可按状态筛选，未传状态时查询全部
        if (onlyOnShelf) {
            wrapper.eq(Book::getStatus, LibraryConstants.BOOK_ON_SHELF);
        } else if (query.getStatus() != null) {
            wrapper.eq(Book::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(Book::getId);

        Page<Book> page = bookMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), query.getPage(), query.getSize());
    }

    public Book getById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BizException(404, "图书不存在");
        }
        return book;
    }

    /**
     * 新增图书并默认上架，可借数量等于馆藏总数。
     *
     * @param request 图书参数
     * @return 新增后的图书
     * @throws BizException ISBN 重复时抛出 409
     */
    @Transactional(rollbackFor = Exception.class)
    public Book create(BookSaveRequest request) {
        ensureIsbnUnique(request.getIsbn(), null);
        Book book = new Book();
        copyRequest(request, book);
        book.setAvailableCopies(request.getTotalCopies());
        book.setStatus(LibraryConstants.BOOK_ON_SHELF);
        bookMapper.insert(book);
        return bookMapper.selectById(book.getId());
    }

    /**
     * 编辑图书；修改馆藏总数时保证可借数量不小于 0。
     *
     * @param id      图书 ID
     * @param request 图书参数
     * @return 修改后的图书
     * @throws BizException 图书不存在、ISBN 重复或馆藏总数小于借出数量时抛出
     */
    @Transactional(rollbackFor = Exception.class)
    public Book update(Long id, BookSaveRequest request) {
        Book old = getById(id);
        ensureIsbnUnique(request.getIsbn(), id);

        int borrowed = old.getTotalCopies() - old.getAvailableCopies();
        int newAvailable = request.getTotalCopies() - borrowed;
        if (newAvailable < 0) {
            throw new BizException(400, "馆藏总数不能小于当前借出数量（" + borrowed + " 本）");
        }

        copyRequest(request, old);
        old.setAvailableCopies(newAvailable);
        bookMapper.updateById(old);
        return getById(id);
    }

    /**
     * 上架或下架图书。
     *
     * @param id     图书 ID
     * @param status 1 上架 0 下架
     * @return 修改后的图书
     */
    @Transactional(rollbackFor = Exception.class)
    public Book updateStatus(Long id, Integer status) {
        Book book = getById(id);
        book.setStatus(status);
        bookMapper.updateById(book);
        return getById(id);
    }

    /**
     * 逻辑删除图书，存在未归还记录时禁止删除。
     *
     * @param id 图书 ID
     * @throws BizException 有未归还记录时抛出 409
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getById(id);
        Long active = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getBookId, id)
                .eq(BorrowRecord::getStatus, LibraryConstants.BORROW_STATUS_BORROWED));
        if (active > 0) {
            throw new BizException(409, "该图书仍有未归还的借阅记录，无法删除");
        }
        // 逻辑删除保留历史借阅记录，满足课程规则的 deleted 字段要求
        bookMapper.deleteById(id);
    }

    /**
     * 馆藏统计：种类、馆藏总量、可借、借出与上架数量。
     *
     * @return 统计数据
     */
    public Map<String, Object> stats() {
        List<Book> books = bookMapper.selectList(null);
        int titles = books.size();
        int totalCopies = books.stream().mapToInt(Book::getTotalCopies).sum();
        int available = books.stream().mapToInt(Book::getAvailableCopies).sum();
        long onShelf = books.stream()
                .filter(book -> Integer.valueOf(LibraryConstants.BOOK_ON_SHELF).equals(book.getStatus()))
                .count();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("titles", titles);
        stats.put("totalCopies", totalCopies);
        stats.put("available", available);
        stats.put("borrowed", totalCopies - available);
        stats.put("onShelf", onShelf);
        return stats;
    }

    private void copyRequest(BookSaveRequest request, Book book) {
        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setIsbn(request.getIsbn().trim());
        book.setPublisher(request.getPublisher());
        book.setCategory(request.getCategory());
        book.setPrice(request.getPrice() == null ? BigDecimal.ZERO : request.getPrice());
        book.setTotalCopies(request.getTotalCopies());
        book.setDescription(request.getDescription());
    }

    private void ensureIsbnUnique(String isbn, Long excludeId) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<Book>()
                .eq(Book::getIsbn, isbn.trim());
        if (excludeId != null) {
            wrapper.ne(Book::getId, excludeId);
        }
        if (bookMapper.selectCount(wrapper) > 0) {
            throw new BizException(409, "ISBN 已存在，请检查后重新填写");
        }
    }
}
