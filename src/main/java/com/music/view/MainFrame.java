package com.music.view;

import com.music.dao.MusicDAO;
import com.music.model.Music;
import com.music.util.ExportUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 主界面窗口 (v2.0 UI Upgrade)
 */
public class MainFrame extends JFrame {
    private final MusicDAO dao;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    // 缓存当前表格显示的数据，用于点击某一行时找到对应的真实对象
    private List<Music> currentDataList = new ArrayList<>();

    public MainFrame() {
        this.dao = new MusicDAO();
        initUI();
        refreshTable();
    }

    private void initUI() {
        setTitle("音乐管理系统 v2.0");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // === 1. 顶部工具栏 (美化版) ===
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // 增加内边距

        JButton addBtn = createStyledButton("新建歌曲", new Color(0, 184, 148));
        JButton editBtn = createStyledButton("编辑选中", new Color(9, 132, 227));
        JButton deleteBtn = createStyledButton("删除选中", new Color(214, 48, 49));

        JButton refreshBtn = new JButton("刷新");

        searchField = new JTextField(15);
        // 让搜索框稍微高一点，好看
        searchField.putClientProperty("JTextField.leadingIcon", UIManager.getIcon("Tree.searchIcon"));

        JButton searchBtn = new JButton("搜索");
        JButton statsBtn = new JButton("统计");
        JButton exportBtn = new JButton("导出Excel");

        // 事件绑定
        addBtn.addActionListener(e -> openEditDialog(null));
        editBtn.addActionListener(e -> editSelectedMusic()); // 新增编辑逻辑
        deleteBtn.addActionListener(e -> deleteSelectedMusic());
        refreshBtn.addActionListener(e -> { searchField.setText(""); refreshTable(); });
        searchBtn.addActionListener(e -> doSearch());
        statsBtn.addActionListener(e -> showStatistics());
        exportBtn.addActionListener(e -> exportData());

        toolBar.add(addBtn);
        toolBar.add(Box.createHorizontalStrut(5)); // 间距
        toolBar.add(editBtn);
        toolBar.add(Box.createHorizontalStrut(5));
        toolBar.add(deleteBtn);
        toolBar.add(new JToolBar.Separator());

        toolBar.add(new JLabel("  "));
        toolBar.add(searchField);
        toolBar.add(searchBtn);
        toolBar.add(refreshBtn);

        toolBar.add(Box.createHorizontalGlue());
        toolBar.add(statsBtn);
        toolBar.add(exportBtn);

        add(toolBar, BorderLayout.NORTH);

        // === 2. 中间表格 (隐藏真实ID，显示序号) ===
        // 列名：注意第一列叫“序号”，不再显示数据库ID
        String[] columnNames = {"序号", "歌名", "歌手", "专辑", "年份", "流派"};

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(30); // 增加行高，更现代
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        // 设置序号列宽度
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);

        // 居中显示
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer); // 年份也居中

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // 去掉边框
        add(scrollPane, BorderLayout.CENTER);

        // === 3. 底部 ===
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusPanel.add(new JLabel(" 系统就绪"), BorderLayout.WEST);
        add(statusPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 12));
        return btn;
    }

    private void openEditDialog(Music music) {
        // 如果传入 null 则是添加，否则是编辑
        MusicDialog dialog = new MusicDialog(this, dao, music);
        dialog.setVisible(true);
    }

    public void refreshTable() {
        List<Music> list = dao.getAllMusic();
        updateTableData(list);
    }

    private void doSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshTable();
            return;
        }
        List<Music> results = dao.searchMusic(keyword);
        updateTableData(results);
    }

    // 核心逻辑：渲染表格时生成序号 1...N
    private void updateTableData(List<Music> list) {
        // 1. 更新内存中的数据列表
        this.currentDataList = list;

        // 2. 更新界面
        tableModel.setRowCount(0);
        int seq = 1; // 序号从1开始
        for (Music m : list) {
            Object[] rowData = {
                    seq++, // 动态序号，与数据库ID无关
                    m.getTitle(),
                    m.getArtist(),
                    m.getAlbum(),
                    m.getYear(),
                    m.getGenre()
            };
            tableModel.addRow(rowData);
        }
    }

    // 编辑选中功能
    private void editSelectedMusic() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一首歌曲！");
            return;
        }
        // 通过行号，去 List 中拿真实的 Music 对象
        Music musicToEdit = currentDataList.get(selectedRow);
        openEditDialog(musicToEdit);
    }

    private void deleteSelectedMusic() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一行！");
            return;
        }

        // 通过 List 获取真实对象
        Music m = currentDataList.get(selectedRow);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除歌曲: " + m.getTitle() + " 吗?",
                "确认删除", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteMusic(m.getId())) {
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败");
            }
        }
    }

    private void showStatistics() {
        List<Music> all = dao.getAllMusic();
        int total = all.size();
        Map<String, Integer> genreCount = new HashMap<>();
        for (Music m : all) {
            String g = m.getGenre();
            if (g == null || g.isEmpty()) g = "Unknown";
            genreCount.put(g, genreCount.getOrDefault(g, 0) + 1);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("总曲目数: ").append(total).append("\n\n流派分布:\n");
        for (Map.Entry<String, Integer> entry : genreCount.entrySet()) {
            sb.append(String.format("- %s: %d\n", entry.getKey(), entry.getValue()));
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "统计分析", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出数据");
        fileChooser.setSelectedFile(new File("music_data.csv"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".csv")) file = new File(file.getAbsolutePath() + ".csv");
            if (ExportUtil.exportToCSV(file, currentDataList)) {
                JOptionPane.showMessageDialog(this, "导出成功！");
            } else {
                JOptionPane.showMessageDialog(this, "导出失败");
            }
        }
    }
}