package com.example.hotelbyassel;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnSignIn, btnExit;
    private TextView tvSignUp;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        // FirebaseAuth инициализация
        mAuth = FirebaseAuth.getInstance();

        // UI элементы
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvSignUp = findViewById(R.id.tvSignUp);
        btnExit = findViewById(R.id.btnExit);

        // Проверка текущего пользователя
        checkCurrentUser();

        // Кнопка "Войти"
        btnSignIn.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (validateInput(email, password)) {
                loginUser(email, password);
            }
        });

        // Текст "Зарегистрироваться"
        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        // Кнопка "Выход"
        btnExit.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        checkCurrentUser();
    }

    private void checkCurrentUser() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private boolean validateInput(String email, String password) {
        // Проверка пустых полей
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(LoginActivity.this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Базовая проверка email формата
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(LoginActivity.this, "Введите корректный email", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Минимальная длина пароля
        if (password.length() < 6) {
            Toast.makeText(LoginActivity.this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void loginUser(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Toast.makeText(LoginActivity.this, "Вход выполнен успешно!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        String errorMessage = task.getException() != null ?
                                task.getException().getMessage() : "Неизвестная ошибка";

                        handleLoginError(errorMessage);
                    }
                });
    }

    private void handleLoginError(String errorMessage) {
        if (errorMessage.contains("The email address is badly formatted")) {
            Toast.makeText(LoginActivity.this, "Ошибка: Неверный формат email", Toast.LENGTH_SHORT).show();
        } else if (errorMessage.contains("There is no user record corresponding to this identifier")) {
            Toast.makeText(LoginActivity.this, "Ошибка: Аккаунт с таким email не найден", Toast.LENGTH_SHORT).show();
        } else if (errorMessage.contains("The password is invalid")) {
            Toast.makeText(LoginActivity.this, "Ошибка: Неверный пароль", Toast.LENGTH_SHORT).show();
        } else if (errorMessage.contains("too many requests")) {
            Toast.makeText(LoginActivity.this, "Слишком много попыток. Попробуйте позже", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(LoginActivity.this, "Ошибка: " + errorMessage, Toast.LENGTH_SHORT).show();
        }
    }
}