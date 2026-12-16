package com.example.library7.vo;

import java.util.List;

/**
 * 数据看板聚合视图：一次请求返回总览、热门图书、读者排行与分类分布。
 *
 * @author 169Java
 * @date 2026-12-16
 */
public class DashboardVO {

    private DashboardOverviewVO overview;
    private List<PopularBookVO> popularBooks;
    private List<ReaderRankingVO> readerRanking;
    private List<CategoryDistributionVO> categoryDistribution;

    public DashboardOverviewVO getOverview() {
        return overview;
    }

    public void setOverview(DashboardOverviewVO overview) {
        this.overview = overview;
    }

    public List<PopularBookVO> getPopularBooks() {
        return popularBooks;
    }

    public void setPopularBooks(List<PopularBookVO> popularBooks) {
        this.popularBooks = popularBooks;
    }

    public List<ReaderRankingVO> getReaderRanking() {
        return readerRanking;
    }

    public void setReaderRanking(List<ReaderRankingVO> readerRanking) {
        this.readerRanking = readerRanking;
    }

    public List<CategoryDistributionVO> getCategoryDistribution() {
        return categoryDistribution;
    }

    public void setCategoryDistribution(List<CategoryDistributionVO> categoryDistribution) {
        this.categoryDistribution = categoryDistribution;
    }
}
