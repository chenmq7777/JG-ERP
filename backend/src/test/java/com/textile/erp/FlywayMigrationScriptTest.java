package com.textile.erp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FlywayMigrationScriptTest {

    @Test
    void v22_should_use_mysql_modify_column_syntax_for_finishing_unit_price() throws IOException {
        String script = Files.readString(Path.of(
                "src/main/resources/db/migration/V22__widen_finishing_processing_unit_price_scale.sql"));
        String normalized = script.replaceAll("\\s+", " ").trim().toLowerCase();

        assertTrue(
                normalized.contains("modify column unit_price decimal(18, 4) not null"),
                "V22 迁移必须使用 MySQL 的 MODIFY COLUMN 语法，并显式保留 NOT NULL 约束");
    }
}
