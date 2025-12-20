package com.music.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 欢迎界面
 */
public class WelcomeFrame extends JFrame {

    public WelcomeFrame() {
        initUI();
    }

    private void initUI() {
        // 无边框模式
        setUndecorated(true);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 背景面板
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // 绘制渐变背景
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(45, 52, 54),
                        getWidth(), getHeight(), new Color(99, 110, 114));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(new BorderLayout());

        // 标题
        JLabel titleLabel = new JLabel("Music Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.CENTER);

        // 提示文字
        JLabel tipLabel = new JLabel(">>> Press Any Key to Start <<<", SwingConstants.CENTER);
        tipLabel.setFont(new Font("Consolas", Font.PLAIN, 16));
        tipLabel.setForeground(new Color(223, 230, 233));
        tipLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 50, 0));
        panel.add(tipLabel, BorderLayout.SOUTH);

        add(panel);

        // 监听键盘任意键
        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                enterSystem();
            }
        });

        // 监听鼠标点击
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                enterSystem();
            }
        });

        // 必须设置焦点，否则键盘监听可能失效
        setFocusable(true);
        requestFocus();
    }

    private void enterSystem() {
        // 关闭欢迎页，打开主页
        this.dispose();

        SwingUtilities.invokeLater(() -> {
            MainFrame main = new MainFrame();
            main.setVisible(true);
        });
    }
}