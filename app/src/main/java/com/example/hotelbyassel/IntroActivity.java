package com.example.hotelbyassel;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class IntroActivity extends AppCompatActivity {

    // Объявляем кнопки
    private Button btnGetStarted;
    private TextView signInText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro); // Заменить на правильный XML layout для этой страницы

        // Инициализируем кнопки и текст
        btnGetStarted = findViewById(R.id.btnGetStarted);
        signInText = findViewById(R.id.signIn);

        // Устанавливаем слушатель нажатия на кнопку "Бастау"
        btnGetStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Создаем Intent для перехода на LoginActivity
                Intent intent = new Intent(IntroActivity.this, LoginActivity.class);
                startActivity(intent); // Запускаем Activity
                finish(); // Закрываем текущую активность (если нужно)
            }
        });

        // Устанавливаем слушатель нажатия на текст "Тіркелу үшін мынаны басыңыз"
        signInText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Создаем Intent для перехода на SyncAppActivity
                Intent intent = new Intent(IntroActivity.this, SignUpActivity.class);
                startActivity(intent); // Запускаем Activity для регистрации
            }
        });
    }
}
