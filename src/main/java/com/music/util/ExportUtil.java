package com.music.util;

import com.music.model.Music;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * 数据导出工具类
 */
public class ExportUtil {

    /**
     * 将音乐列表导出为 CSV 文件
     * @param file 目标文件
     * @param musicList 数据列表
     * @return 成功返回 true
     */
    public static boolean exportToCSV(File file, List<Music> musicList) {
        // 使用 try-with-resources 自动关闭流
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // 1. 写入 BOM (Byte Order Mark)，防止 Excel 打开中文乱码
            writer.write("\uFEFF");

            // 2. 写入表头
            writer.write("ID,歌名,歌手,专辑,年份,流派");
            writer.newLine();

            // 3. 写入数据
            for (Music m : musicList) {
                String line = String.format("%d,%s,%s,%s,%s,%s",
                        m.getId(),
                        escapeCSV(m.getTitle()),
                        escapeCSV(m.getArtist()),
                        escapeCSV(m.getAlbum()),
                        escapeCSV(m.getYear()),
                        escapeCSV(m.getGenre())
                );
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 处理 CSV 特殊字符 (如逗号)
    private static String escapeCSV(String data) {
        if (data == null) return "";
        // 如果包含逗号或双引号，需要用双引号包起来
        if (data.contains(",") || data.contains("\"")) {
            return "\"" + data.replace("\"", "\"\"") + "\"";
        }
        return data;
    }
}