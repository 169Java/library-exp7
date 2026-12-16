package com.example.library7.mapper;

import com.example.library7.vo.CategoryDistributionVO;
import com.example.library7.vo.DashboardOverviewVO;
import com.example.library7.vo.PopularBookVO;
import com.example.library7.vo.ReaderRankingVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据看板统计查询：使用聚合 SQL 在数据库端完成计数、排行与分组。
 *
 * @author 169Java
 * @date 2026-12-16
 */
public interface DashboardMapper {

    /**
     * 总览指标：图书种类、馆藏册数、可借册数、读者数、借阅中、逾期数与累计借阅数。
     *
     * @return 总览指标
     */
    @Select("SELECT " +
            "(SELECT COUNT(*) FROM book WHERE deleted = 0) AS bookTitles, " +
            "(SELECT COALESCE(SUM(total_copies), 0) FROM book WHERE deleted = 0) AS totalCopies, " +
            "(SELECT COALESCE(SUM(available_copies), 0) FROM book WHERE deleted = 0) AS availableCopies, " +
            "(SELECT COUNT(*) FROM reader WHERE deleted = 0) AS readerCount, " +
            "(SELECT COUNT(*) FROM borrow_record WHERE status = 'BORROWED') AS activeBorrowCount, " +
            "(SELECT COUNT(*) FROM borrow_record WHERE status = 'BORROWED' AND due_date < CURDATE()) AS overdueCount, " +
            "(SELECT COUNT(*) FROM borrow_record) AS totalBorrowCount")
    DashboardOverviewVO selectOverview();

    /**
     * 热门图书排行：按历史借阅次数倒序。
     *
     * @param limit 返回条数
     * @return 热门图书列表
     */
    @Select("SELECT b.id AS bookId, b.title, b.author, b.category, COUNT(br.id) AS borrowCount " +
            "FROM borrow_record br " +
            "JOIN book b ON br.book_id = b.id " +
            "WHERE b.deleted = 0 " +
            "GROUP BY b.id, b.title, b.author, b.category " +
            "ORDER BY borrowCount DESC, b.id ASC LIMIT #{limit}")
    List<PopularBookVO> selectPopularBooks(@Param("limit") int limit);

    /**
     * 读者借阅排行榜：统计累计借阅数与当前借阅中数量。
     *
     * @param limit 返回条数
     * @return 读者排行列表
     */
    @Select("SELECT r.id AS readerId, r.name, r.username, COUNT(br.id) AS borrowCount, " +
            "SUM(CASE WHEN br.status = 'BORROWED' THEN 1 ELSE 0 END) AS activeCount " +
            "FROM borrow_record br " +
            "JOIN reader r ON br.reader_id = r.id " +
            "WHERE r.deleted = 0 " +
            "GROUP BY r.id, r.name, r.username " +
            "ORDER BY borrowCount DESC, r.id ASC LIMIT #{limit}")
    List<ReaderRankingVO> selectReaderRanking(@Param("limit") int limit);

    /**
     * 馆藏分类分布：按分类统计书目数与馆藏册数。
     *
     * @return 分类分布列表
     */
    @Select("SELECT COALESCE(NULLIF(category, ''), '未分类') AS category, " +
            "COUNT(*) AS titleCount, COALESCE(SUM(total_copies), 0) AS copyCount " +
            "FROM book WHERE deleted = 0 " +
            "GROUP BY COALESCE(NULLIF(category, ''), '未分类') " +
            "ORDER BY copyCount DESC, category ASC")
    List<CategoryDistributionVO> selectCategoryDistribution();
}
