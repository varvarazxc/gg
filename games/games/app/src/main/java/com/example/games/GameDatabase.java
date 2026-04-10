package com.example.games;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {GameEntity.class}, version = 2, exportSchema = false)  // ← version 2
public abstract class GameDatabase extends RoomDatabase {
    public abstract GameDao gameDao();

    private static volatile GameDatabase INSTANCE;

    public static GameDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (GameDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    GameDatabase.class,
                                    "games_database"
                            )
                            .fallbackToDestructiveMigration()  // ← ПЕРЕСОЗДАСТ БД (старые данные удалятся)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}