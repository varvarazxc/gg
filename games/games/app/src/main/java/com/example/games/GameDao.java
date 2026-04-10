package com.example.games;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface GameDao {
    // Получить игры только конкретного пользователя
    @Query("SELECT * FROM games WHERE userId = :userId ORDER BY title ASC")
    LiveData<List<GameEntity>> getUserGames(String userId);

    // Вставить игру
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(GameEntity game);

    // Обновить игру
    @Update
    void update(GameEntity game);

    // Удалить игру
    @Delete
    void delete(GameEntity game);

    // Удалить все игры пользователя
    @Query("DELETE FROM games WHERE userId = :userId")
    void deleteUserGames(String userId);
}