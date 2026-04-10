package com.music;

import com.formdev.flatlaf.FlatLightLaf;
import com.music.util.DBUtil;
import com.music.view.WelcomeFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // 1. 初始化数据库
        DBUtil.initializeDatabase();

        // 2. 设置 UI 主题 (FlatLaf)
        try {
            FlatDarkLaf.setup(); // 使用现代亮色主题
            // 如果你喜欢暗色，可以用 FlatLightLaf.setup();
        } catch (Exception e) {
            System.err.println("Theme setup failed.");
        }

        // 3. 启动欢迎页
        SwingUtilities.invokeLater(() -> {
            WelcomeFrame welcome = new WelcomeFrame();
            welcome.setVisible(true);
        });
    }
}

