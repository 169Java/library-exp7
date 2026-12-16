package com.example.library7.service;

import com.example.library7.vo.CategoryDistributionVO;
import com.example.library7.vo.DashboardOverviewVO;
import com.example.library7.vo.DashboardVO;
import com.example.library7.vo.PopularBookVO;
import com.example.library7.vo.ReaderRankingVO;

import java.util.List;

/**
 * 数据看板业务接口：聚合借阅、图书与读者统计数据。
 *
 * @author 169Java
 * @date 2026-12-16
 */
public interface DashboardService {

    /**
     * 获取完整看板数据。
     *
     * @param limit 排行条数
     * @return 看板聚合数据
     */
    DashboardVO getDashboard(int limit);

    /**
     * 获取总览指标。
     *
     * @return 总览指标
     */
    DashboardOverviewVO getOverview();

    /**
     * 获取热门图书排行。
     *
     * @param limit 返回条数
     * @return 热门图书列表
     */
    List<PopularBookVO> getPopularBooks(int limit);

    /**
     * 获取读者借阅排行。
     *
     * @param limit 返回条数
     * @return 读者排行列表
     */
    List<ReaderRankingVO> getReaderRanking(int limit);

    /**
     * 获取馆藏分类分布，percentage 为按馆藏册数计算的占比。
     *
     * @return 分类分布列表
     */
    List<CategoryDistributionVO> getCategoryDistribution();
}
