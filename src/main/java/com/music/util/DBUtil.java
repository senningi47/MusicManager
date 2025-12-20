package com.music.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库工具类
 * 负责获取数据库连接和初始化表结构
 */
public class DBUtil {
    // 数据库文件名为 music.db，将自动生成在项目根目录
    private static final String DB_URL = "jdbc:sqlite:music.db";

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * 初始化数据库
     * 如果表不存在，则创建表
     */
    public static void initializeDatabase() {
        // SQL 语句：创建 music 表
        String sql = """
            CREATE TABLE IF NOT EXISTS music (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                artist TEXT NOT NULL,
                album TEXT,
                year TEXT,
                genre TEXT
            );
        """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            System.out.println("数据库初始化成功 (Database initialized).");

        } catch (SQLException e) {
            System.err.println("数据库初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}