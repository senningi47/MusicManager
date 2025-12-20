package com.music.dao;

import com.music.model.Music;
import com.music.util.DBUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// 按顺序执行测试方法，保证逻辑连贯
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MusicDaoTest {

    private static MusicDAO dao;

    @BeforeAll
    public static void setup() {
        // 1. 确保数据库表存在
        DBUtil.initializeDatabase();
        // 2. 初始化 DAO
        dao = new MusicDAO();
    }

    @Test
    @Order(1)
    public void testAddMusic() {
        System.out.println("测试: 添加音乐");
        Music m = new Music("测试歌曲", "测试歌手", "测试专辑", "2024", "Pop");
        boolean result = dao.addMusic(m);
        assertTrue(result, "添加音乐应该返回 true");
    }

    @Test
    @Order(2)
    public void testSearchMusic() {
        System.out.println("测试: 搜索音乐");
        List<Music> results = dao.searchMusic("测试歌曲");
        assertFalse(results.isEmpty(), "应该能搜到刚才添加的歌曲");
        assertEquals("测试歌手", results.get(0).getArtist());
    }

    @Test
    @Order(3)
    public void testDeleteMusic() {
        System.out.println("测试: 删除音乐");
        // 先找到刚才那首歌的 ID
        List<Music> results = dao.searchMusic("测试歌曲");
        if (!results.isEmpty()) {
            int id = results.get(0).getId();
            boolean deleted = dao.deleteMusic(id);
            assertTrue(deleted, "删除操作应该成功");

            // 确认真的删掉了
            List<Music> check = dao.searchMusic("测试歌曲");
            assertTrue(check.isEmpty(), "删除后应该搜不到了");
        }
    }
}