package com.example.library7.vo;

/**
 * 馆藏分类分布项，percentage 由 Service 根据馆藏册数计算。
 *
 * @author 169Java
 * @date 2026-12-16
 */
public class CategoryDistributionVO {

    private String category;
    private long titleCount;
    private long copyCount;
    private double percentage;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getTitleCount() {
        return titleCount;
    }

    public void setTitleCount(long titleCount) {
        this.titleCount = titleCount;
    }

    public long getCopyCount() {
        return copyCount;
    }

    public void setCopyCount(long copyCount) {
        this.copyCount = copyCount;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }
}
