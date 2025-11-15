package com.example.hotelbyassel;

import android.util.Log;

public class SimpleEmailSender {

    public static boolean sendOTP(String email, String otpCode) {
        try {
            // В реальном приложении здесь будет интеграция с:
            // - SMTP сервером
            // - Firebase Functions
            // - Email API (SendGrid, Mailgun и т.д.)
            // - Android Intent для отправки через email приложения

            Log.d("EMAIL", "OTP отправлен на " + email + ": " + otpCode);

            // Для демонстрации всегда возвращаем true
            // В продакшене замените на реальную отправку
            return true;

        } catch (Exception e) {
            Log.e("EMAIL", "Ошибка отправки: " + e.getMessage());
            return false;
        }
    }
}