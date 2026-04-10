package com.example.games;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameViewModel extends AndroidViewModel {

    private GameDao gameDao;
    private LiveData<List<GameEntity>> userGames;
    private ExecutorService executorService;
    private String currentUserId;

    public GameViewModel(Application application) {
        super(application);
        GameDatabase database = GameDatabase.getInstance(application);
        gameDao = database.gameDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    // Установить текущего пользователя и загрузить его игры
    public void setCurrentUser(String userId) {
        this.currentUserId = userId;
        userGames = gameDao.getUserGames(userId);
    }

    // Получить игры текущего пользователя
    public LiveData<List<GameEntity>> getUserGames() {
        return userGames;
    }

    // Добавить игру (автоматически подставляем userId)
    public void insert(GameEntity game) {
        executorService.execute(() -> {
            game.setUserId(currentUserId);
            gameDao.insert(game);
        });
    }

    // Обновить игру
    public void update(GameEntity game) {
        executorService.execute(() -> gameDao.update(game));
    }

    // Удалить игру
    public void delete(GameEntity game) {
        executorService.execute(() -> gameDao.delete(game));
    }

    // Очистить все игры пользователя (при выходе из аккаунта)
    public void clearUserGames() {
        executorService.execute(() -> gameDao.deleteUserGames(currentUserId));
    }
}