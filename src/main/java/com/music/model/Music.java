package com.music.model;

/**
 * 音乐实体类 (POJO)
 * 对应数据库中的 music 表
 */
public class Music {
    private Integer id;       // 唯一标识
    private String title;     // 歌名
    private String artist;    // 歌手
    private String album;     // 专辑
    private String year;      // 发行年份
    private String genre;     // 流派

    // 无参构造
    public Music() {}

    // 全参构造
    public Music(Integer id, String title, String artist, String album, String year, String genre) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.year = year;
        this.genre = genre;
    }

    // 新增：用于创建新对象的构造函数 (不包含 ID，因为 ID 由数据库生成)
    public Music(String title, String artist, String album, String year, String genre) {
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.year = year;
        this.genre = genre;
    }

    // 只需要 title 和 artist 的构造 (最简录入)
    public Music(String title, String artist) {
        this.title = title;
        this.artist = artist;
        this.album = "";
        this.year = "";
        this.genre = "";
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    @Override
    public String toString() {
        return title + " - " + artist;
    }
}