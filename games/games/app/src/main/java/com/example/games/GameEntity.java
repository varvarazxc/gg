package com.example.games;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "games")
public class GameEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String userId;        // ← НОВОЕ ПОЛЕ! ID пользователя
    private String title;
    private String platform;
    private int hoursPlayed;
    private boolean hasPlatinum;
    private boolean replay;

    // Конструктор (с userId)
    public GameEntity(String userId, String title, String platform, int hoursPlayed, boolean hasPlatinum, boolean replay) {
        this.userId = userId;
        this.title = title;
        this.platform = platform;
        this.hoursPlayed = hoursPlayed;
        this.hasPlatinum = hasPlatinum;
        this.replay = replay;
    }

    // Геттеры
    public int getId() { return id; }
    public String getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getPlatform() { return platform; }
    public int getHoursPlayed() { return hoursPlayed; }
    public boolean isHasPlatinum() { return hasPlatinum; }
    public boolean isReplay() { return replay; }

    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setTitle(String title) { this.title = title; }
    public void setPlatform(String platform) { this.platform = platform; }
    public void setHoursPlayed(int hoursPlayed) { this.hoursPlayed = hoursPlayed; }
    public void setHasPlatinum(boolean hasPlatinum) { this.hasPlatinum = hasPlatinum; }
    public void setReplay(boolean replay) { this.replay = replay; }
}