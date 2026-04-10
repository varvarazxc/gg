package com.example.games;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private TextInputLayout tilEmail, tilPassword;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sharedPreferences = getSharedPreferences("GamePrefs", MODE_PRIVATE);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        TextView tvGuest = findViewById(R.id.tvGuest);

        // Проверяем, есть ли уже сохраненный пользователь
        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            goToMain();
        }

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndLogin();
            }
        });

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRegisterDialog();
            }
        });

        tvGuest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Гостевой вход - создаём уникальный ID
                String guestId = "guest_" + System.currentTimeMillis();
                sharedPreferences.edit()
                        .putBoolean("isLoggedIn", true)
                        .putString("currentUserId", guestId)  // ← СОХРАНЯЕМ ID ГОСТЯ
                        .putString("userEmail", guestId)
                        .apply();
                goToMain();
            }
        });

        // Очищаем ошибки при вводе
        etEmail.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    tilEmail.setError(null);
                }
            }
        });

        etPassword.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    tilPassword.setError(null);
                }
            }
        });
    }

    private void validateAndLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Валидация email
        if (email.isEmpty()) {
            tilEmail.setError("Введите email");
            tilEmail.requestFocus();
            return;
        }

        if (!isValidEmail(email)) {
            tilEmail.setError("Введите корректный email (пример: name@mail.ru)");
            tilEmail.requestFocus();
            return;
        }

        // Валидация пароля
        if (password.isEmpty()) {
            tilPassword.setError("Введите пароль");
            tilPassword.requestFocus();
            return;
        }

        // Проверка существования пользователя
        String savedEmail = sharedPreferences.getString("userEmail", "");
        String savedPassword = sharedPreferences.getString("userPassword", "");

        if (!email.equals(savedEmail)) {
            tilEmail.setError("Пользователь с таким email не найден");
            tilEmail.requestFocus();
            return;
        }

        if (!password.equals(savedPassword)) {
            tilPassword.setError("Неверный пароль");
            tilPassword.requestFocus();
            return;
        }

        // Всё хорошо - вход, сохраняем currentUserId
        sharedPreferences.edit()
                .putBoolean("isLoggedIn", true)
                .putString("currentUserId", email)  // ← СОХРАНЯЕМ ID ПОЛЬЗОВАТЕЛЯ (email)
                .apply();

        Toast.makeText(this, "Добро пожаловать!", Toast.LENGTH_SHORT).show();
        goToMain();
    }

    private void showRegisterDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_register, null);

        TextInputEditText etRegEmail = view.findViewById(R.id.etRegEmail);
        TextInputEditText etRegPassword = view.findViewById(R.id.etRegPassword);
        TextInputEditText etRegConfirm = view.findViewById(R.id.etRegConfirm);

        TextInputLayout tilRegEmail = view.findViewById(R.id.tilRegEmail);
        TextInputLayout tilRegPassword = view.findViewById(R.id.tilRegPassword);
        TextInputLayout tilRegConfirm = view.findViewById(R.id.tilRegConfirm);

        android.app.AlertDialog dialog = builder.create();
        dialog.setView(view);

        // Очищаем ошибки при вводе
        etRegEmail.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) tilRegEmail.setError(null);
            }
        });

        etRegPassword.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) tilRegPassword.setError(null);
            }
        });

        etRegConfirm.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) tilRegConfirm.setError(null);
            }
        });

        // Кнопка регистрации
        com.google.android.material.button.MaterialButton btnRegisterSubmit = new com.google.android.material.button.MaterialButton(this);
        btnRegisterSubmit.setText("ЗАРЕГИСТРИРОВАТЬСЯ");
        btnRegisterSubmit.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        btnRegisterSubmit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getColor(R.color.success)));
        btnRegisterSubmit.setTextColor(getColor(R.color.background));
        btnRegisterSubmit.setCornerRadius(12);

        android.widget.LinearLayout layout = (android.widget.LinearLayout) view;
        layout.addView(btnRegisterSubmit);

        btnRegisterSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Валидация регистрации
                String email = etRegEmail.getText().toString().trim();
                String password = etRegPassword.getText().toString().trim();
                String confirm = etRegConfirm.getText().toString().trim();

                // Проверка email
                if (email.isEmpty()) {
                    tilRegEmail.setError("Введите email");
                    tilRegEmail.requestFocus();
                    return;
                }

                if (!isValidEmail(email)) {
                    tilRegEmail.setError("Введите корректный email (пример: name@mail.ru)");
                    tilRegEmail.requestFocus();
                    return;
                }

                // Проверка, что email не занят
                String existingEmail = sharedPreferences.getString("userEmail", "");
                if (!existingEmail.isEmpty() && email.equals(existingEmail)) {
                    tilRegEmail.setError("Этот email уже зарегистрирован");
                    tilRegEmail.requestFocus();
                    return;
                }

                // Проверка пароля
                if (password.isEmpty()) {
                    tilRegPassword.setError("Введите пароль");
                    tilRegPassword.requestFocus();
                    return;
                }

                if (password.length() < 6) {
                    tilRegPassword.setError("Пароль должен быть не менее 6 символов");
                    tilRegPassword.requestFocus();
                    return;
                }

                // Проверка совпадения паролей
                if (!password.equals(confirm)) {
                    tilRegConfirm.setError("Пароли не совпадают");
                    tilRegConfirm.requestFocus();
                    return;
                }

                if (confirm.isEmpty()) {
                    tilRegConfirm.setError("Подтвердите пароль");
                    tilRegConfirm.requestFocus();
                    return;
                }

                // Всё хорошо - сохраняем, включая currentUserId
                sharedPreferences.edit()
                        .putString("userEmail", email)
                        .putString("userPassword", password)
                        .putBoolean("isLoggedIn", true)
                        .putString("currentUserId", email)  // ← СОХРАНЯЕМ ID ПОЛЬЗОВАТЕЛЯ
                        .apply();

                Toast.makeText(LoginActivity.this, "Регистрация успешна!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                goToMain();
            }
        });

        dialog.show();
    }

    // Метод для проверки корректности email
    private boolean isValidEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        return email.matches(emailPattern);
    }

    private void goToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}