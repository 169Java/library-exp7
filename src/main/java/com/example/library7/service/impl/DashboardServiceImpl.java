package com.example.library7.service.impl;

import com.example.library7.mapper.DashboardMapper;
import com.example.library7.service.DashboardService;
import com.example.library7.vo.CategoryDistributionVO;
import com.example.library7.vo.DashboardOverviewVO;
import com.example.library7.vo.DashboardVO;
import com.example.library7.vo.PopularBookVO;
import com.example.library7.vo.ReaderRankingVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 数据看板业务实现：调用统计 Mapper，并计算分类占比等派生指标。
 *
 * @author 169Java
 * @date 2026-12-16
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    public DashboardServiceImpl(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    @Override
    public DashboardVO getDashboard(int limit) {
        DashboardVO dashboard = new DashboardVO();
        dashboard.setOverview(getOverview());
        dashboard.setPopularBooks(getPopularBooks(limit));
        dashboard.setReaderRanking(getReaderRanking(limit));
        dashboard.setCategoryDistribution(getCategoryDistribution());
        return dashboard;
    }

    @Override
    public DashboardOverviewVO getOverview() {
        DashboardOverviewVO overview = dashboardMapper.selectOverview();
        return overview == null ? new DashboardOverviewVO() : overview;
    }

    @Override
    public List<PopularBookVO> getPopularBooks(int limit) {
        return dashboardMapper.selectPopularBooks(limit);
    }

    @Override
    public List<ReaderRankingVO> getReaderRanking(int limit) {
        return dashboardMapper.selectReaderRanking(limit);
    }

    @Override
    public List<CategoryDistributionVO> getCategoryDistribution() {
        List<CategoryDistributionVO> categories = dashboardMapper.selectCategoryDistribution();
        long totalCopies = categories.stream().mapToLong(CategoryDistributionVO::getCopyCount).sum();
        if (totalCopies > 0) {
            for (CategoryDistributionVO category : categories) {
                // 以馆藏册数为权重计算占比，保留 1 位小数，避免前端重复计算
                BigDecimal percentage = BigDecimal.valueOf(category.getCopyCount())
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(totalCopies), 1, RoundingMode.HALF_UP);
                category.setPercentage(percentage.doubleValue());
            }
        }
        return categories;
    }
}
