package com.example.library7.vo;

/**
 * 数据看板总览指标。
 *
 * @author 169Java
 * @date 2026-12-16
 */
public class DashboardOverviewVO {

    private long bookTitles;
    private long totalCopies;
    private long availableCopies;
    private long readerCount;
    private long activeBorrowCount;
    private long overdueCount;
    private long totalBorrowCount;

    public long getBookTitles() {
        return bookTitles;
    }

    public void setBookTitles(long bookTitles) {
        this.bookTitles = bookTitles;
    }

    public long getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(long totalCopies) {
        this.totalCopies = totalCopies;
    }

    public long getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(long availableCopies) {
        this.availableCopies = availableCopies;
    }

    public long getReaderCount() {
        return readerCount;
    }

    public void setReaderCount(long readerCount) {
        this.readerCount = readerCount;
    }

    public long getActiveBorrowCount() {
        return activeBorrowCount;
    }

    public void setActiveBorrowCount(long activeBorrowCount) {
        this.activeBorrowCount = activeBorrowCount;
    }

    public long getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(long overdueCount) {
        this.overdueCount = overdueCount;
    }

    public long getTotalBorrowCount() {
        return totalBorrowCount;
    }

    public void setTotalBorrowCount(long totalBorrowCount) {
        this.totalBorrowCount = totalBorrowCount;
    }
}
