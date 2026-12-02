package com.example.library7.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.library7.common.LibraryConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@TableName("borrow_record")
public class BorrowRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long readerId;

    private Long bookId;

    private LocalDate borrowDate;

    private LocalDate dueDate;

    private LocalDate returnDate;

    /** BORROWED 借阅中 / RETURNED 已归还 */
    private String status;

    /** 已续借次数 */
    private Integer renewCount;

    /** 最近一次续借时间 */
    private LocalDateTime lastRenewTime;

    private LocalDateTime createTime;

    @TableField(exist = false)
    private String bookTitle;

    @TableField(exist = false)
    private String readerName;

    @TableField(exist = false)
    private String readerUsername;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReaderId() {
        return readerId;
    }

    public void setReaderId(Long readerId) {
        this.readerId = readerId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getRenewCount() {
        return renewCount == null ? 0 : renewCount;
    }

    public void setRenewCount(Integer renewCount) {
        this.renewCount = renewCount;
    }

    public LocalDateTime getLastRenewTime() {
        return lastRenewTime;
    }

    public void setLastRenewTime(LocalDateTime lastRenewTime) {
        this.lastRenewTime = lastRenewTime;
    }

    /**
     * 是否逾期：借阅中按当前日期判断，已归还按实际归还日期判断。
     *
     * @return true 表示存在逾期
     */
    public boolean isOverdue() {
        return getOverdueDays() > 0;
    }

    /**
     * 逾期天数，未逾期返回 0。
     *
     * @return 逾期天数
     */
    public long getOverdueDays() {
        if (dueDate == null) {
            return 0;
        }
        LocalDate endDate = LibraryConstants.BORROW_STATUS_RETURNED.equals(status)
                ? returnDate : LocalDate.now();
        if (endDate == null || !endDate.isAfter(dueDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, endDate);
    }

    /**
     * 逾期罚金，按每天固定金额计算，未逾期为 0。
     *
     * @return 罚金金额
     */
    public BigDecimal getFine() {
        return LibraryConstants.OVERDUE_FINE_PER_DAY.multiply(BigDecimal.valueOf(getOverdueDays()));
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getReaderUsername() {
        return readerUsername;
    }

    public void setReaderUsername(String readerUsername) {
        this.readerUsername = readerUsername;
    }
}
