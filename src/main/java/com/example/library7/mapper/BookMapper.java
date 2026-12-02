package com.example.library7.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.library7.entity.Book;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 图书数据访问：库存增减使用带条件的原子更新，避免并发借阅导致超借。
 *
 * @author 169Java
 * @date 2026-12-02
 */
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 原子扣减可借库存，仅当图书上架且有库存时才成功。
     *
     * @param bookId 图书 ID
     * @return 受影响行数，0 表示库存不足或图书不可借
     */
    @Update("UPDATE book SET available_copies = available_copies - 1, update_time = NOW() " +
            "WHERE id = #{bookId} AND deleted = 0 AND status = 1 AND available_copies > 0")
    int decreaseAvailable(@Param("bookId") Long bookId);

    /**
     * 原子归还库存，使用 LEAST 保证可借数量不超过馆藏总数。
     *
     * @param bookId 图书 ID
     * @return 受影响行数
     */
    @Update("UPDATE book SET available_copies = LEAST(available_copies + 1, total_copies), " +
            "update_time = NOW() WHERE id = #{bookId} AND deleted = 0")
    int increaseAvailable(@Param("bookId") Long bookId);
}
