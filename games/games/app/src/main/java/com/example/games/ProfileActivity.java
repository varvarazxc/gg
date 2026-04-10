package com.example.games;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private GameViewModel gameViewModel;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Получаем данные пользователя
        SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("currentUserId", "");
        String currentUserEmail = prefs.getString("userEmail", "");

        // Показываем имя пользователя
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);

        if (currentUserId.startsWith("guest_")) {
            tvProfileName.setText("Гость");
            tvProfileEmail.setText("Временный аккаунт");
        } else {
            String name = currentUserId.split("@")[0];
            tvProfileName.setText(name.substring(0, 1).toUpperCase() + name.substring(1));
            tvProfileEmail.setText(currentUserId);
        }

        // Загружаем статистику
        gameViewModel = new ViewModelProvider(this).get(GameViewModel.class);
        gameViewModel.setCurrentUser(currentUserId);

        gameViewModel.getUserGames().observe(this, games -> {
            updateStatistics(games);
        });

        // Кнопка назад
        MaterialButton btnBackToMain = findViewById(R.id.btnBackToMain);
        btnBackToMain.setOnClickListener(v -> {
            finish();
        });
    }

    private void updateStatistics(List<GameEntity> games) {
        TextView tvTotalGames = findViewById(R.id.tvTotalGames);
        TextView tvTotalHours = findViewById(R.id.tvTotalHours);
        TextView tvTotalPlatinum = findViewById(R.id.tvTotalPlatinum);

        int totalGames = games.size();
        int totalHours = 0;
        int totalPlatinum = 0;

        for (GameEntity game : games) {
            totalHours += game.getHoursPlayed();
            if (game.isHasPlatinum()) {
                totalPlatinum++;
            }
        }

        tvTotalGames.setText(String.valueOf(totalGames));
        tvTotalHours.setText(String.valueOf(totalHours));
        tvTotalPlatinum.setText(String.valueOf(totalPlatinum));
    }
}
