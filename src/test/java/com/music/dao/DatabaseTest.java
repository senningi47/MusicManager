package com.music.dao;

import com.music.util.DBUtil;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseTest {

    @Test
    public void testConnection() {
        // 测试能否获取连接
        try (Connection conn = DBUtil.getConnection()) {
            assertNotNull(conn, "连接对象不应为空");
            System.out.println("测试通过: 数据库连接正常");
        } catch (SQLException e) {
            fail("连接数据库时发生异常: " + e.getMessage());
        }
    }

    @Test
    public void testTableCreation() {
        // 测试表结构初始化
        DBUtil.initializeDatabase();

        // 验证文件是否生成
        File dbFile = new File("music.db");
        assertTrue(dbFile.exists(), "数据库文件 music.db 应该被创建");
        System.out.println("测试通过: 数据库文件已创建");
    }
}