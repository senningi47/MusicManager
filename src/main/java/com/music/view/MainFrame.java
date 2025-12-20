package com.music.view;

import com.music.dao.MusicDAO;
import com.music.model.Music;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 主界面窗口
 */
public class MainFrame extends JFrame {
    private final MusicDAO dao;
    private JTable table;
    private DefaultTableModel tableModel;

    public MainFrame() {
        this.dao = new MusicDAO(); // 初始化 DAO
        initUI();
        refreshTable(); // 启动时加载数据
    }

    private void initUI() {
        setTitle("音乐管理系统 (Music Manager)");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 居中
        setLayout(new BorderLayout());

        // 1. 顶部工具栏
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false); // 不可拖动

        JButton addBtn = new JButton("添加音乐");
        JButton refreshBtn = new JButton("刷新列表");
        // 下面这俩功能我们下一阶段实现，先占位
        JButton deleteBtn = new JButton("删除选中");
        JButton searchBtn = new JButton("搜索");

        addBtn.addActionListener(e -> openAddDialog());
        refreshBtn.addActionListener(e -> refreshTable());

        // 简单的删除功能 (为了方便调试 Stage 3)
        deleteBtn.addActionListener(e -> deleteSelectedMusic());

        toolBar.add(addBtn);
        toolBar.add(new JToolBar.Separator());
        toolBar.add(deleteBtn);
        toolBar.add(new JToolBar.Separator());
        toolBar.add(refreshBtn);

        add(toolBar, BorderLayout.NORTH);

        // 2. 中间表格
        // 定义表头
        String[] columnNames = {"ID", "歌名", "歌手", "专辑", "年份", "流派"};
        // 设为0行，后面动态添加
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格不可直接编辑
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // 3. 底部状态栏 (简单版)
        JLabel statusLabel = new JLabel(" 欢迎使用音乐管理系统 v1.0");
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void openAddDialog() {
        MusicDialog dialog = new MusicDialog(this, dao);
        dialog.setVisible(true);
    }

    /**
     * 从数据库重新读取数据并刷新表格
     */
    public void refreshTable() {
        // 清空现有数据
        tableModel.setRowCount(0);

        // 获取最新列表
        List<Music> musicList = dao.getAllMusic();

        // 填充表格
        for (Music m : musicList) {
            Object[] rowData = {
                    m.getId(),
                    m.getTitle(),
                    m.getArtist(),
                    m.getAlbum(),
                    m.getYear(),
                    m.getGenre()
            };
            tableModel.addRow(rowData);
        }
    }

    private void deleteSelectedMusic() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一行！");
            return;
        }

        // 获取第一列 (ID)
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String title = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除歌曲: " + title + " 吗?",
                "确认删除", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteMusic(id)) {
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败");
            }
        }
    }
}