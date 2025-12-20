package com.music.view;

import com.music.dao.MusicDAO;
import com.music.model.Music;

import javax.swing.*;
import java.awt.*;

public class MusicDialog extends JDialog {
    private final MusicDAO dao;
    private final MainFrame parent;
    private final Music currentMusic; // 如果不为null，说明是编辑模式
    private final boolean isEditMode;

    private JTextField titleField = new JTextField(20);
    private JTextField artistField = new JTextField(20);
    private JTextField albumField = new JTextField(20);
    private JTextField yearField = new JTextField(20);
    private JComboBox<String> genreBox;

    // 构造函数重载：需要传入 music 对象（如果是添加，传入 null）
    public MusicDialog(MainFrame parent, MusicDAO dao, Music music) {
        super(parent, music == null ? "添加新音乐" : "编辑音乐信息", true);
        this.parent = parent;
        this.dao = dao;
        this.currentMusic = music;
        this.isEditMode = (music != null);

        setupUI();
        if (isEditMode) {
            fillData(); // 回显数据
        }
        pack();
        setLocationRelativeTo(parent);
    }

    private void setupUI() {
        setLayout(new BorderLayout(15, 15));

        // 美化面板 padding
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        // 表单
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 15));

        formPanel.add(new JLabel("歌名 (Title)*:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("歌手 (Artist)*:"));
        formPanel.add(artistField);
        formPanel.add(new JLabel("专辑 (Album):"));
        formPanel.add(albumField);
        formPanel.add(new JLabel("年份 (Year):"));
        formPanel.add(yearField);
        formPanel.add(new JLabel("流派 (Genre):"));

        String[] genres = {"Pop", "Rock", "Jazz", "Classical", "Electronic", "R&B", "Folk", "Other"};
        genreBox = new JComboBox<>(genres);
        genreBox.setEditable(true);
        formPanel.add(genreBox);

        contentPanel.add(formPanel, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // 按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JButton saveBtn = new JButton(isEditMode ? "保存修改" : "立即添加");
        JButton cancelBtn = new JButton("取消");

        // 按钮加点颜色
        saveBtn.putClientProperty("JButton.buttonType", "roundRect"); // FlatLaf 样式
        saveBtn.setBackground(new Color(60, 140, 240));
        saveBtn.setForeground(Color.WHITE);

        saveBtn.addActionListener(e -> save());
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void fillData() {
        titleField.setText(currentMusic.getTitle());
        artistField.setText(currentMusic.getArtist());
        albumField.setText(currentMusic.getAlbum());
        yearField.setText(currentMusic.getYear());
        genreBox.setSelectedItem(currentMusic.getGenre());
    }

    private void save() {
        String title = titleField.getText().trim();
        String artist = artistField.getText().trim();
        String album = albumField.getText().trim();
        String year = yearField.getText().trim();
        String genre = (String) genreBox.getSelectedItem();

        if (title.isEmpty() || artist.isEmpty()) {
            JOptionPane.showMessageDialog(this, "歌名和歌手不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success;
        if (isEditMode) {
            // 更新模式
            currentMusic.setTitle(title);
            currentMusic.setArtist(artist);
            currentMusic.setAlbum(album);
            currentMusic.setYear(year);
            currentMusic.setGenre(genre);
            success = dao.updateMusic(currentMusic);
        } else {
            // 添加模式
            Music newMusic = new Music(title, artist, album, year, genre);
            success = dao.addMusic(newMusic);
        }

        if (success) {
            parent.refreshTable();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "操作失败，请重试。", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}