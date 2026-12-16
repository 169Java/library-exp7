package com.example.library7.service;

import com.example.library7.common.BizException;
import com.example.library7.common.LibraryConstants;
import com.example.library7.common.LoginUser;
import com.example.library7.entity.Book;
import com.example.library7.entity.BorrowRecord;
import com.example.library7.entity.Reader;
import com.example.library7.mapper.BookMapper;
import com.example.library7.mapper.BorrowRecordMapper;
import com.example.library7.mapper.ReaderMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 借阅业务单元测试：覆盖借阅、归还、续借的成功路径与主要异常分支。
 *
 * @author 169Java
 * @date 2026-12-16
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BorrowServiceTest {

    @Mock
    private BorrowRecordMapper borrowRecordMapper;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private ReaderMapper readerMapper;

    @InjectMocks
    private BorrowService borrowService;

    private LoginUser readerUser() {
        return new LoginUser(1L, "zhangsan", "张三", LibraryConstants.ROLE_READER);
    }

    private Reader enabledReader() {
        Reader reader = new Reader();
        reader.setId(1L);
        reader.setStatus(1);
        return reader;
    }

    private Book onShelfBook() {
        Book book = new Book();
        book.setId(2L);
        book.setTitle("Java 核心技术");
        book.setStatus(LibraryConstants.BOOK_ON_SHELF);
        book.setTotalCopies(3);
        book.setAvailableCopies(2);
        return book;
    }

    private BorrowRecord borrowedRecord() {
        BorrowRecord record = new BorrowRecord();
        record.setId(5L);
        record.setReaderId(1L);
        record.setBookId(2L);
        record.setBorrowDate(LocalDate.now().minusDays(5));
        record.setDueDate(LocalDate.now().plusDays(25));
        record.setStatus(LibraryConstants.BORROW_STATUS_BORROWED);
        record.setRenewCount(0);
        return record;
    }

    @Test
    void borrowShouldCreateRecordAndDecreaseStock() {
        when(readerMapper.selectById(1L)).thenReturn(enabledReader());
        when(bookMapper.selectById(2L)).thenReturn(onShelfBook());
        when(borrowRecordMapper.selectCount(any())).thenReturn(0L);
        when(bookMapper.decreaseAvailable(2L)).thenReturn(1);
        when(borrowRecordMapper.insert(any(BorrowRecord.class))).thenAnswer(invocation -> {
            BorrowRecord record = invocation.getArgument(0);
            record.setId(99L);
            return 1;
        });
        BorrowRecord saved = new BorrowRecord();
        saved.setId(99L);
        when(borrowRecordMapper.selectById(99L)).thenReturn(saved);

        BorrowRecord result = borrowService.borrow(readerUser(), 2L);

        assertNotNull(result);
        ArgumentCaptor<BorrowRecord> captor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordMapper).insert(captor.capture());
        assertEquals(LocalDate.now().plusDays(LibraryConstants.BORROW_DAYS), captor.getValue().getDueDate());
        assertEquals(LibraryConstants.BORROW_STATUS_BORROWED, captor.getValue().getStatus());
        verify(bookMapper).decreaseAvailable(2L);
    }

    @Test
    void borrowShouldRejectWhenReachLimit() {
        when(readerMapper.selectById(1L)).thenReturn(enabledReader());
        when(bookMapper.selectById(2L)).thenReturn(onShelfBook());
        when(borrowRecordMapper.selectCount(any())).thenReturn((long) LibraryConstants.MAX_BORROW_COUNT);

        BizException exception = assertThrows(BizException.class,
                () -> borrowService.borrow(readerUser(), 2L));

        assertEquals(409, exception.getCode());
        assertTrue(exception.getMessage().contains("最多同时借阅"));
        verify(bookMapper, never()).decreaseAvailable(anyLong());
    }

    @Test
    void borrowShouldRejectDuplicateBorrow() {
        when(readerMapper.selectById(1L)).thenReturn(enabledReader());
        when(bookMapper.selectById(2L)).thenReturn(onShelfBook());
        when(borrowRecordMapper.selectCount(any())).thenReturn(1L);

        BizException exception = assertThrows(BizException.class,
                () -> borrowService.borrow(readerUser(), 2L));

        assertEquals(409, exception.getCode());
        assertTrue(exception.getMessage().contains("尚未归还"));
    }

    @Test
    void borrowShouldRejectWhenReaderHasOverdueRecord() {
        when(readerMapper.selectById(1L)).thenReturn(enabledReader());
        when(bookMapper.selectById(2L)).thenReturn(onShelfBook());
        when(borrowRecordMapper.selectCount(any())).thenReturn(0L, 0L, 1L);

        BizException exception = assertThrows(BizException.class,
                () -> borrowService.borrow(readerUser(), 2L));

        assertEquals(409, exception.getCode());
        assertTrue(exception.getMessage().contains("逾期未还"));
    }

    @Test
    void borrowShouldRejectOffShelfBook() {
        Book book = onShelfBook();
        book.setStatus(LibraryConstants.BOOK_OFF_SHELF);
        when(readerMapper.selectById(1L)).thenReturn(enabledReader());
        when(bookMapper.selectById(2L)).thenReturn(book);

        BizException exception = assertThrows(BizException.class,
                () -> borrowService.borrow(readerUser(), 2L));

        assertEquals(409, exception.getCode());
        assertTrue(exception.getMessage().contains("下架"));
    }

    @Test
    void borrowShouldRejectWhenStockIsInsufficient() {
        when(readerMapper.selectById(1L)).thenReturn(enabledReader());
        when(bookMapper.selectById(2L)).thenReturn(onShelfBook());
        when(borrowRecordMapper.selectCount(any())).thenReturn(0L);
        when(bookMapper.decreaseAvailable(2L)).thenReturn(0);

        BizException exception = assertThrows(BizException.class,
                () -> borrowService.borrow(readerUser(), 2L));

        assertEquals(409, exception.getCode());
        assertTrue(exception.getMessage().contains("无可借库存"));
        verify(borrowRecordMapper, never()).insert(any(BorrowRecord.class));
    }

    @Test
    void returnShouldUpdateStatusAndIncreaseStock() {
        BorrowRecord record = borrowedRecord();
        when(borrowRecordMapper.selectById(5L)).thenReturn(record);
        when(borrowRecordMapper.updateById(any(BorrowRecord.class))).thenReturn(1);

        BorrowRecord result = borrowService.returnBook(readerUser(), 5L);

        assertEquals(LibraryConstants.BORROW_STATUS_RETURNED, result.getStatus());
        assertEquals(LocalDate.now(), result.getReturnDate());
        verify(bookMapper).increaseAvailable(2L);
    }

    @Test
    void returnShouldRejectRepeatedReturn() {
        BorrowRecord record = borrowedRecord();
        record.setStatus(LibraryConstants.BORROW_STATUS_RETURNED);
        when(borrowRecordMapper.selectById(5L)).thenReturn(record);

        BizException exception = assertThrows(BizException.class,
                () -> borrowService.returnBook(readerUser(), 5L));

        assertEquals(409, exception.getCode());
        assertTrue(exception.getMessage().contains("无需重复"));
        verify(bookMapper, never()).increaseAvailable(anyLong());
    }

    @Test
    void renewShouldRejectOverdueRecord() {
        BorrowRecord record = borrowedRecord();
        record.setDueDate(LocalDate.now().minusDays(1));
        when(borrowRecordMapper.selectById(5L)).thenReturn(record);

        BizException exception = assertThrows(BizException.class,
                () -> borrowService.renew(readerUser(), 5L));

        assertEquals(409, exception.getCode());
        assertTrue(exception.getMessage().contains("已逾期"));
    }

    @Test
    void renewShouldRejectWhenRenewCountReachedLimit() {
        BorrowRecord record = borrowedRecord();
        record.setRenewCount(LibraryConstants.MAX_RENEW_COUNT);
        when(borrowRecordMapper.selectById(5L)).thenReturn(record);

        BizException exception = assertThrows(BizException.class,
                () -> borrowService.renew(readerUser(), 5L));

        assertEquals(409, exception.getCode());
        assertTrue(exception.getMessage().contains("最大续借次数"));
    }

    @Test
    void renewShouldExtendDueDateAndIncreaseCount() {
        BorrowRecord record = borrowedRecord();
        record.setDueDate(LocalDate.now().plusDays(10));
        record.setRenewCount(1);
        when(borrowRecordMapper.selectById(5L)).thenReturn(record);
        when(borrowRecordMapper.updateById(any(BorrowRecord.class))).thenReturn(1);

        BorrowRecord result = borrowService.renew(readerUser(), 5L);

        assertEquals(2, result.getRenewCount());
        assertEquals(LocalDate.now().plusDays(10 + LibraryConstants.RENEW_DAYS), result.getDueDate());
        assertNotNull(result.getLastRenewTime());
    }
}
