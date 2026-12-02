package com.example.library7.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 轻量数据库迁移：为已存在的旧库补充新增字段，保证升级后无需手工删库。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@Component
public class DatabaseMigration implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseMigration.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        addColumnIfMissing("book", "status",
                "ALTER TABLE book ADD COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1 上架 0 下架'");
        addColumnIfMissing("book", "deleted",
                "ALTER TABLE book ADD COLUMN deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 正常 1 已删除'");
        addColumnIfMissing("reader", "deleted",
                "ALTER TABLE reader ADD COLUMN deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 正常 1 已删除'");
        addColumnIfMissing("borrow_record", "renew_count",
                "ALTER TABLE borrow_record ADD COLUMN renew_count INT NOT NULL DEFAULT 0 COMMENT '已续借次数'");
        addColumnIfMissing("borrow_record", "last_renew_time",
                "ALTER TABLE borrow_record ADD COLUMN last_renew_time DATETIME DEFAULT NULL COMMENT '最近续借时间'");
    }

    private void addColumnIfMissing(String tableName, String columnName, String ddl) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class, tableName, columnName);
        if (count != null && count == 0) {
            jdbcTemplate.execute(ddl);
            log.info("数据库迁移：{}.{} 字段已补充", tableName, columnName);
        }
    }
}
