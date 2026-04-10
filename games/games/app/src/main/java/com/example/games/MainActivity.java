package com.example.games;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.SharedPreferences;
import android.content.Intent;
import android.widget.ImageView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private GameViewModel gameViewModel;
    private GameAdapter adapter;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("currentUserId", "");

        if (currentUserId.isEmpty()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        RecyclerView recyclerView = findViewById(R.id.rvGames);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new GameAdapter();
        recyclerView.setAdapter(adapter);

        gameViewModel = new ViewModelProvider(this).get(GameViewModel.class);
        gameViewModel.setCurrentUser(currentUserId);

        gameViewModel.getUserGames().observe(this, games -> {
            adapter.setGames(games);
            if (games.isEmpty()) {
                Toast.makeText(this, "Добавьте первую игру!", Toast.LENGTH_LONG).show();
            }
        });

        adapter.setOnItemClickListener(game -> showDialog(game));

        // ========== ИКОНКА ПРОФИЛЯ (НОВАЯ) ==========
        ImageView ivProfile = findViewById(R.id.ivProfile);
        if (ivProfile != null) {
            ivProfile.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);
            });
        }

        // Кнопка выхода
        ImageView ivLogout = findViewById(R.id.ivLogout);
        ivLogout.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Выход")
                    .setMessage("Вы уверены?")
                    .setPositiveButton("Да", (dialog, which) -> {
                        prefs.edit().clear().apply();
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Нет", null)
                    .show();
        });

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> showDialog(null));
    }

    private void showDialog(final GameEntity existingGame) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit, null);

        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etPlatform = view.findViewById(R.id.etPlatform);
        EditText etHours = view.findViewById(R.id.etHours);
        CheckBox cbPlatinum = view.findViewById(R.id.cbPlatinum);
        CheckBox cbReplay = view.findViewById(R.id.cbReplay);

        if (existingGame != null) {
            etTitle.setText(existingGame.getTitle());
            etPlatform.setText(existingGame.getPlatform());
            etHours.setText(String.valueOf(existingGame.getHoursPlayed()));
            cbPlatinum.setChecked(existingGame.isHasPlatinum());
            cbReplay.setChecked(existingGame.isReplay());
            builder.setTitle("Редактировать игру");
        } else {
            builder.setTitle("Добавить игру");
        }

        builder.setView(view);
        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String platform = etPlatform.getText().toString().trim();
            String hoursStr = etHours.getText().toString().trim();

            if (title.isEmpty() || platform.isEmpty() || hoursStr.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            int hours = Integer.parseInt(hoursStr);
            boolean hasPlatinum = cbPlatinum.isChecked();
            boolean replay = cbReplay.isChecked();

            if (existingGame == null) {
                GameEntity newGame = new GameEntity(currentUserId, title, platform, hours, hasPlatinum, replay);
                gameViewModel.insert(newGame);
                Toast.makeText(this, "Игра добавлена", Toast.LENGTH_SHORT).show();
            } else {
                existingGame.setTitle(title);
                existingGame.setPlatform(platform);
                existingGame.setHoursPlayed(hours);
                existingGame.setHasPlatinum(hasPlatinum);
                existingGame.setReplay(replay);
                gameViewModel.update(existingGame);
                Toast.makeText(this, "Игра обновлена", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Отмена", null);

        if (existingGame != null) {
            builder.setNeutralButton("Удалить", (dialog, which) -> {
                gameViewModel.delete(existingGame);
                Toast.makeText(this, "Игра удалена", Toast.LENGTH_SHORT).show();
            });
        }

        builder.show();
    }
}