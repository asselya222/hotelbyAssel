package com.example.hotelbyassel;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignUpActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etConfirmPassword;
    private Button btnSignUp;
    private TextView tvSignIn;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Firebase инициализация
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference();

        // UI элементы
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvSignIn = findViewById(R.id.tvSignIn);
        progressBar = findViewById(R.id.progressBar);

        // Кнопка регистрации
        btnSignUp.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            if (validateInput(email, password, confirmPassword)) {
                signUpUser(email, password);
            }
        });

        // Текст "Войти"
        tvSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private boolean validateInput(String email, String password, String confirmPassword) {
        // Проверка пустых полей
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(SignUpActivity.this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Базовая проверка email формата
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(SignUpActivity.this, "Введите корректный email", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Минимальная длина пароля
        if (password.length() < 6) {
            Toast.makeText(SignUpActivity.this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Проверка совпадения паролей
        if (!password.equals(confirmPassword)) {
            Toast.makeText(SignUpActivity.this, "Пароли не совпадают", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void signUpUser(String email, String password) {
        progressBar.setVisibility(View.VISIBLE);
        btnSignUp.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    progressBar.setVisibility(View.GONE);
                    btnSignUp.setEnabled(true);

                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        // Сохраняем базовую информацию пользователя в Realtime Database
                        if (user != null) {
                            saveUserToDatabase(user.getUid(), email);
                        }
                    } else {
                        handleSignUpError(task.getException());
                    }
                });
    }

    private void saveUserToDatabase(String userId, String email) {
        // Используем конструктор с 4 параметрами
        User userData = new User(userId, email, "User", "Basic");

        databaseReference.child("users").child(userId).setValue(userData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(SignUpActivity.this, "Регистрация прошла успешно!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(SignUpActivity.this, "Ошибка сохранения данных пользователя", Toast.LENGTH_SHORT).show();
                });
    }

    private void handleSignUpError(Exception exception) {
        String errorMessage = exception != null ? exception.getMessage() : "Неизвестная ошибка";

        if (errorMessage.contains("email address is already in use")) {
            Toast.makeText(SignUpActivity.this,
                    "Этот email уже зарегистрирован. Перейдите на страницу входа.",
                    Toast.LENGTH_LONG).show();

            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        } else if (errorMessage.contains("weak password")) {
            Toast.makeText(SignUpActivity.this, "Пароль слишком слабый", Toast.LENGTH_SHORT).show();
        } else if (errorMessage.contains("too many requests")) {
            Toast.makeText(SignUpActivity.this, "Слишком много попыток. Попробуйте позже", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(SignUpActivity.this, "Ошибка регистрации: " + errorMessage, Toast.LENGTH_SHORT).show();
        }
    }
}