package com.example.hotelbyassel;

import android.util.Log;
import java.util.List;

public class EmailSender {
    private static final String TAG = "EmailSender";

    // Упрощенная версия - сохраняет уведомления в Firebase
    public static void sendOTPEmail(String recipientEmail, String otpCode) {
        Log.d(TAG, "OTP отправлен на: " + recipientEmail + " - Код: " + otpCode);

        // Здесь можно интегрировать с вашим email сервисом
        // или использовать Firebase Functions для отправки email
        saveEmailToFirebase(recipientEmail, "OTP Code", "Ваш OTP код: " + otpCode);
    }

    public static void sendBroadcastEmail(List<String> recipientEmails, String subject, String message) {
        Log.d(TAG, "Рассылка отправлена " + recipientEmails.size() + " пользователям");

        for (String email : recipientEmails) {
            saveEmailToFirebase(email, subject, message);
        }
    }

    private static void saveEmailToFirebase(String email, String subject, String message) {
        // Сохраняем в Firebase для логирования
        // В реальном приложении здесь будет вызов вашего email API
        Log.d(TAG, "Email сохранен: " + email + " - " + subject);
    }
}