package com.example.library7.common;

import java.math.BigDecimal;

/**
 * 图书管理业务常量：集中管理状态值、借阅规则与金额，避免魔法值散落在代码中。
 *
 * @author 169Java
 * @date 2026-12-02
 */
public final class LibraryConstants {

    private LibraryConstants() {
    }

    /** 单个读者最多同时借阅数量 */
    public static final int MAX_BORROW_COUNT = 5;

    /** 首次借阅期限（天） */
    public static final int BORROW_DAYS = 30;

    /** 最多续借次数 */
    public static final int MAX_RENEW_COUNT = 2;

    /** 每次续借延长天数 */
    public static final int RENEW_DAYS = 30;

    /** 逾期罚金：元/天 */
    public static final BigDecimal OVERDUE_FINE_PER_DAY = new BigDecimal("0.50");

    /** 图书状态：上架 */
    public static final int BOOK_ON_SHELF = 1;

    /** 图书状态：下架 */
    public static final int BOOK_OFF_SHELF = 0;

    /** 借阅记录状态：借阅中 */
    public static final String BORROW_STATUS_BORROWED = "BORROWED";

    /** 借阅记录状态：已归还 */
    public static final String BORROW_STATUS_RETURNED = "RETURNED";

    /** 角色：管理员 */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 角色：读者 */
    public static final String ROLE_READER = "READER";

    /** JWT 请求头 */
    public static final String TOKEN_HEADER = "Authorization";

    /** JWT 前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";
}
