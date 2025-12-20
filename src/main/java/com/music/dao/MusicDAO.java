package com.music.dao;

import com.music.model.Music;
import com.music.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 音乐数据访问对象 (DAO)
 * 封装所有与 Music 表相关的增删改查操作
 */
public class MusicDAO {

    /**
     * 添加一首音乐
     * @param music 音乐对象
     * @return 成功返回 true，失败返回 false
     */
    public boolean addMusic(Music music) {
        String sql = "INSERT INTO music (title, artist, album, year, genre) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, music.getTitle());
            pstmt.setString(2, music.getArtist());
            pstmt.setString(3, music.getAlbum());
            pstmt.setString(4, music.getYear());
            pstmt.setString(5, music.getGenre());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取所有音乐列表 (修改：按 ID 倒序排列，最新的在最前面)
     */
    public List<Music> getAllMusic() {
        List<Music> list = new ArrayList<>();
        // 修改了 SQL：ORDER BY id DESC
        String sql = "SELECT * FROM music ORDER BY id DESC";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToMusic(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 新增功能：更新音乐信息
     */
    public boolean updateMusic(Music music) {
        String sql = "UPDATE music SET title=?, artist=?, album=?, year=?, genre=? WHERE id=?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, music.getTitle());
            pstmt.setString(2, music.getArtist());
            pstmt.setString(3, music.getAlbum());
            pstmt.setString(4, music.getYear());
            pstmt.setString(5, music.getGenre());
            pstmt.setInt(6, music.getId()); // 根据 ID 更新

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据关键词搜索音乐 (支持歌名或歌手模糊查询)
     * @param keyword 搜索关键词
     * @return 匹配的音乐列表
     */
    public List<Music> searchMusic(String keyword) {
        List<Music> list = new ArrayList<>();
        // 使用 % 进行模糊匹配
        String sql = "SELECT * FROM music WHERE title LIKE ? OR artist LIKE ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToMusic(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 根据 ID 删除音乐
     * @param id 音乐 ID
     * @return 成功返回 true
     */
    public boolean deleteMusic(int id) {
        String sql = "DELETE FROM music WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 辅助方法：将数据库结果集映射为 Music 对象
    private Music mapResultSetToMusic(ResultSet rs) throws SQLException {
        return new Music(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("artist"),
                rs.getString("album"),
                rs.getString("year"),
                rs.getString("genre")
        );
    }
}