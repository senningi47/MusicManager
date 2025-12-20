package com.music.view;

import com.music.dao.MusicDAO;
import com.music.model.Music;
import com.music.util.ExportUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 主界面窗口 (Stage 4 Update)
 */
public class MainFrame extends JFrame {
    private final MusicDAO dao;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField; // 搜索框

    public MainFrame() {
        this.dao = new MusicDAO();
        initUI();
        refreshTable();
    }

    private void initUI() {
        setTitle("音乐管理系统 (Music Manager)");
        setSize(900, 600); //稍微调大一点
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // === 1. 顶部工具栏 ===
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton addBtn = new JButton("添加音乐");
        JButton deleteBtn = new JButton("删除选中");
        JButton refreshBtn = new JButton("刷新全部");

        // 搜索区域
        searchField = new JTextField(15);
        JButton searchBtn = new JButton("搜索");

        // 高级功能
        JButton statsBtn = new JButton("统计");
        JButton exportBtn = new JButton("导出数据");

        // 绑定事件
        addBtn.addActionListener(e -> openAddDialog());
        deleteBtn.addActionListener(e -> deleteSelectedMusic());
        refreshBtn.addActionListener(e -> {
            searchField.setText(""); // 清空搜索框
            refreshTable();
        });

        searchBtn.addActionListener(e -> doSearch());
        statsBtn.addActionListener(e -> showStatistics());
        exportBtn.addActionListener(e -> exportData());

        // 添加组件到工具栏
        toolBar.add(addBtn);
        toolBar.add(deleteBtn);
        toolBar.add(new JToolBar.Separator());

        toolBar.add(new JLabel(" 🔍 "));
        toolBar.add(searchField);
        toolBar.add(searchBtn);
        toolBar.add(refreshBtn);

        toolBar.add(Box.createHorizontalGlue()); // 让后面的按钮靠右
        toolBar.add(statsBtn);
        toolBar.add(exportBtn);

        add(toolBar, BorderLayout.NORTH);

        // === 2. 中间表格 ===
        String[] columnNames = {"ID", "歌名", "歌手", "专辑", "年份", "流派"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        // 设置一下列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(50); // ID 列窄一点
        table.getColumnModel().getColumn(1).setPreferredWidth(200); // 歌名宽一点

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // === 3. 底部状态栏 ===
        JLabel statusLabel = new JLabel(" Ready.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void openAddDialog() {
        MusicDialog dialog = new MusicDialog(this, dao);
        dialog.setVisible(true);
    }

    /**
     * 刷新表格 (显示所有数据)
     */
    public void refreshTable() {
        List<Music> list = dao.getAllMusic();
        updateTableData(list);
    }

    /**
     * 执行搜索
     */
    private void doSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshTable();
            return;
        }
        List<Music> results = dao.searchMusic(keyword);
        updateTableData(results);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "未找到相关音乐");
        }
    }

    /**
     * 统一更新表格数据的辅助方法
     */
    private void updateTableData(List<Music> list) {
        tableModel.setRowCount(0);
        for (Music m : list) {
            Object[] rowData = {
                    m.getId(), m.getTitle(), m.getArtist(), m.getAlbum(), m.getYear(), m.getGenre()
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
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String title = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除歌曲: " + title + " 吗?",
                "确认删除", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteMusic(id)) {
                // 如果当前是在搜索状态下删除，应该刷新搜索结果，为了简单，这里直接刷新全部
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败");
            }
        }
    }

    /**
     * 显示统计信息
     */
    private void showStatistics() {
        List<Music> all = dao.getAllMusic();
        int total = all.size();

        // 简单的流派统计
        Map<String, Integer> genreCount = new HashMap<>();
        for (Music m : all) {
            String g = m.getGenre();
            if (g == null || g.isEmpty()) g = "Unknown";
            genreCount.put(g, genreCount.getOrDefault(g, 0) + 1);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== 音乐库统计 ===\n\n");
        sb.append("总曲目数: ").append(total).append("\n\n");
        sb.append("流派分布:\n");
        for (Map.Entry<String, Integer> entry : genreCount.entrySet()) {
            sb.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        JOptionPane.showMessageDialog(this, sb.toString(), "统计分析", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 导出数据
     */
    private void exportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出数据");
        fileChooser.setSelectedFile(new File("music_backup.csv"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            // 自动加上 .csv 后缀
            if (!fileToSave.getAbsolutePath().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }

            // 导出当前表格中的数据（如果是搜索结果，就只导出搜索结果）
            // 这里为了简单，我们导出数据库里的所有数据
            boolean success = ExportUtil.exportToCSV(fileToSave, dao.getAllMusic());

            if (success) {
                JOptionPane.showMessageDialog(this, "导出成功！\n文件位置: " + fileToSave.getAbsolutePath());
            } else {
                JOptionPane.showMessageDialog(this, "导出失败，请重试。", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}