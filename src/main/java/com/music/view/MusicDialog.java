package com.music.view;

import com.music.dao.MusicDAO;
import com.music.model.Music;

import javax.swing.*;
import java.awt.*;

/**
 * 音乐信息编辑/添加对话框
 */
public class MusicDialog extends JDialog {
    private final MusicDAO dao;
    private final MainFrame parent;

    private JTextField titleField = new JTextField(20);
    private JTextField artistField = new JTextField(20);
    private JTextField albumField = new JTextField(20);
    private JTextField yearField = new JTextField(20);
    private JComboBox<String> genreBox;

    public MusicDialog(MainFrame parent, MusicDAO dao) {
        super(parent, "添加音乐", true); // true 表示模态窗口(阻塞父窗口)
        this.parent = parent;
        this.dao = dao;

        setupUI();
        pack(); // 自动调整大小
        setLocationRelativeTo(parent); // 居中显示
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));

        // 1. 表单区域 (使用网格布局)
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("歌名 (Title)*:"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("歌手 (Artist)*:"));
        formPanel.add(artistField);

        formPanel.add(new JLabel("专辑 (Album):"));
        formPanel.add(albumField);

        formPanel.add(new JLabel("年份 (Year):"));
        formPanel.add(yearField);

        formPanel.add(new JLabel("流派 (Genre):"));
        String[] genres = {"Pop", "Rock", "Jazz", "Classical", "Electronic", "Other"};
        genreBox = new JComboBox<>(genres);
        genreBox.setEditable(true); // 允许用户输入自定义流派
        formPanel.add(genreBox);

        add(formPanel, BorderLayout.CENTER);

        // 2. 按钮区域
        JPanel buttonPanel = new JPanel();
        JButton saveBtn = new JButton("保存");
        JButton cancelBtn = new JButton("取消");

        saveBtn.addActionListener(e -> saveMusic());
        cancelBtn.addActionListener(e -> dispose()); // 关闭窗口

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void saveMusic() {
        String title = titleField.getText().trim();
        String artist = artistField.getText().trim();
        String album = albumField.getText().trim();
        String year = yearField.getText().trim();
        String genre = (String) genreBox.getSelectedItem();

        // 简单校验
        if (title.isEmpty() || artist.isEmpty()) {
            JOptionPane.showMessageDialog(this, "歌名和歌手不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建对象
        Music music = new Music(title, artist, album, year, genre);

        // 保存到数据库
        if (dao.addMusic(music)) {
            JOptionPane.showMessageDialog(this, "保存成功！");
            parent.refreshTable(); // 刷新父窗口表格
            dispose(); // 关闭对话框
        } else {
            JOptionPane.showMessageDialog(this, "保存失败，请检查数据库。", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}