package com.example.library7.controller;

import com.example.library7.common.ApiResponse;
import com.example.library7.service.AuthService;
import com.example.library7.service.DashboardService;
import com.example.library7.vo.CategoryDistributionVO;
import com.example.library7.vo.DashboardOverviewVO;
import com.example.library7.vo.DashboardVO;
import com.example.library7.vo.PopularBookVO;
import com.example.library7.vo.ReaderRankingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据看板接口：为管理端提供总览、热门图书、读者排行与馆藏分类分布。
 *
 * @author 169Java
 * @date 2026-12-16
 */
@Validated
@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "05. 数据看板", description = "借阅排行榜、热门图书与馆藏分类分布（管理员）")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuthService authService;

    public DashboardController(DashboardService dashboardService, AuthService authService) {
        this.dashboardService = dashboardService;
        this.authService = authService;
    }

    @GetMapping
    @Operation(summary = "完整看板数据", description = "一次返回总览、热门图书、读者排行与分类分布")
    public ApiResponse<DashboardVO> dashboard(
            @RequestParam(defaultValue = "5") @Min(value = 1, message = "排行条数必须大于 0")
            @Max(value = 20, message = "排行条数不能超过 20") int limit,
            HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(dashboardService.getDashboard(limit));
    }

    @GetMapping("/overview")
    @Operation(summary = "总览指标")
    public ApiResponse<DashboardOverviewVO> overview(HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(dashboardService.getOverview());
    }

    @GetMapping("/popular-books")
    @Operation(summary = "热门图书排行")
    public ApiResponse<List<PopularBookVO>> popularBooks(
            @RequestParam(defaultValue = "5") @Min(1) @Max(20) int limit,
            HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(dashboardService.getPopularBooks(limit));
    }

    @GetMapping("/reader-ranking")
    @Operation(summary = "读者借阅排行榜")
    public ApiResponse<List<ReaderRankingVO>> readerRanking(
            @RequestParam(defaultValue = "5") @Min(1) @Max(20) int limit,
            HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(dashboardService.getReaderRanking(limit));
    }

    @GetMapping("/category-distribution")
    @Operation(summary = "馆藏分类分布")
    public ApiResponse<List<CategoryDistributionVO>> categoryDistribution(HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok(dashboardService.getCategoryDistribution());
    }
}
