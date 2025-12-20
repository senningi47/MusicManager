package com.music;

import com.music.util.DBUtil;
import com.music.view.MainFrame;

import javax.swing.*;

/**
 * 程序入口类
 */
public class App {
    public static void main(String[] args) {
        // 1. 初始化数据库
        DBUtil.initializeDatabase();

        // 2. 启动 GUI (在事件调度线程中运行，保证线程安全)
        SwingUtilities.invokeLater(() -> {
            // 设置系统原生外观风格 (可选，让界面稍微好看点)
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}