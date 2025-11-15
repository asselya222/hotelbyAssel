package com.example.hotelbyassel;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class AdminLoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, otpLayout;
    private com.google.android.material.textfield.TextInputEditText etAdminEmail, etOTPCode;
    private com.google.android.material.button.MaterialButton btnRequestOTP, btnLogin;
    private TextView tvTimer;
    private ProgressBar progressBar;
    private DatabaseReference adminsRef, otpRef;
    private CountDownTimer countDownTimer;
    private String generatedOTP;
    private long timeRemaining = 0;
    private String currentOtpId;

    private static final String TAG = "AdminLogin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        emailLayout = findViewById(R.id.emailLayout);
        otpLayout = findViewById(R.id.otpLayout);
        etAdminEmail = findViewById(R.id.etAdminEmail);
        etOTPCode = findViewById(R.id.etOTPCode);
        btnRequestOTP = findViewById(R.id.btnRequestOTP);
        btnLogin = findViewById(R.id.btnLogin);
        tvTimer = findViewById(R.id.tvTimer);
        progressBar = findViewById(R.id.progressBar);

        adminsRef = FirebaseDatabase.getInstance().getReference("admins");
        otpRef = FirebaseDatabase.getInstance().getReference("otp_sessions");

        // Установите тестовый email для удобства
        etAdminEmail.setText("izbaskhanaselkhan@gmail.com");

        otpLayout.setVisibility(View.GONE);
        btnLogin.setVisibility(View.GONE);
        tvTimer.setVisibility(View.GONE);
    }

    private void setupClickListeners() {
        btnRequestOTP.setOnClickListener(v -> requestOTP());
        btnLogin.setOnClickListener(v -> verifyOTP());
    }

    private void requestOTP() {
        String email = etAdminEmail.getText().toString().trim();

        if (email.isEmpty()) {
            showEmailError("Email енгізіңіз");
            return;
        }

        if (!isValidEmail(email)) {
            showEmailError("Дұрыс email енгізіңіз");
            return;
        }

        clearEmailError();

        progressBar.setVisibility(View.VISIBLE);
        btnRequestOTP.setEnabled(false);
        btnRequestOTP.setText("OTP жасалуда...");

        // Проверяем существует ли администратор с таким email
        adminsRef.orderByChild("email").equalTo(email).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                progressBar.setVisibility(View.GONE);
                if (dataSnapshot.exists()) {
                    // Администратор найден - генерируем OTP
                    generateAndSendOTP(email);
                } else {
                    showEmailError("Бұл email-мен әкімші табылмады");
                    btnRequestOTP.setEnabled(true);
                    btnRequestOTP.setText("OTP алу");
                    Log.d(TAG, "Админ не найден: " + email);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                btnRequestOTP.setEnabled(true);
                btnRequestOTP.setText("OTP алу");
                Toast.makeText(AdminLoginActivity.this,
                        "Қате: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Ошибка проверки админа: " + databaseError.getMessage());
            }
        });
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void showEmailError(String error) {
        emailLayout.setError(error);
    }

    private void clearEmailError() {
        emailLayout.setError(null);
    }

    private void generateAndSendOTP(String email) {
        Random random = new Random();
        generatedOTP = String.format("%06d", random.nextInt(999999));

        Log.d(TAG, "Генерируем OTP: " + generatedOTP + " для email: " + email);

        currentOtpId = otpRef.push().getKey();
        OTPSession otpSession = new OTPSession();
        otpSession.setOtpId(currentOtpId);
        otpSession.setAdminEmail(email);
        otpSession.setCode(generatedOTP);
        otpSession.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        otpSession.setExpiresAt(System.currentTimeMillis() + 5 * 60 * 1000); // 5 минут
        otpSession.setUsed(false);

        otpRef.child(currentOtpId).setValue(otpSession)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "OTP сохранен в Firebase: " + currentOtpId);

                    // В тестовом режиме показываем OTP
                    Toast.makeText(AdminLoginActivity.this,
                            "Тест режим: OTP = " + generatedOTP, Toast.LENGTH_LONG).show();

                    startOTPTimer();
                    showOTPFields();
                    btnRequestOTP.setText("Қайта жіберу");
                    btnRequestOTP.setEnabled(true);

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminLoginActivity.this,
                            "OTP сақтау кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnRequestOTP.setEnabled(true);
                    btnRequestOTP.setText("OTP алу");
                    Log.e(TAG, "Ошибка сохранения OTP: " + e.getMessage());
                });
    }

    private void showOTPFields() {
        otpLayout.setVisibility(View.VISIBLE);
        btnLogin.setVisibility(View.VISIBLE);
        tvTimer.setVisibility(View.VISIBLE);
        etOTPCode.requestFocus();
    }

    private void startOTPTimer() {
        timeRemaining = 5 * 60 * 1000; // 5 минут

        countDownTimer = new CountDownTimer(timeRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                tvTimer.setText("Уақыт аяқталды");
                tvTimer.setTextColor(ContextCompat.getColor(AdminLoginActivity.this, R.color.red));
                generatedOTP = null;
                btnLogin.setEnabled(false);
                Log.d(TAG, "Таймер OTP истек");
            }
        }.start();
    }

    private void updateTimerText() {
        int minutes = (int) (timeRemaining / 1000) / 60;
        int seconds = (int) (timeRemaining / 1000) % 60;
        String timeText = String.format("Уақыт: %02d:%02d", minutes, seconds);
        tvTimer.setText(timeText);

        if (timeRemaining < 30000) {
            tvTimer.setTextColor(ContextCompat.getColor(this, R.color.red));
        } else if (timeRemaining < 60000) {
            tvTimer.setTextColor(ContextCompat.getColor(this, R.color.black));
        } else {
            tvTimer.setTextColor(ContextCompat.getColor(this, R.color.green));
        }
    }

    private void verifyOTP() {
        String enteredOTP = etOTPCode.getText().toString().trim();
        String email = etAdminEmail.getText().toString().trim();

        if (enteredOTP.isEmpty()) {
            otpLayout.setError("OTP кодын енгізіңіз");
            return;
        }

        if (enteredOTP.length() != 6) {
            otpLayout.setError("OTP 6 саннан тұруы керек");
            return;
        }

        otpLayout.setError(null);

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);
        btnLogin.setText("Тексерілуде...");

        Log.d(TAG, "Проверяем OTP: " + enteredOTP + " для email: " + email);

        // Ищем OTP по email и коду
        otpRef.orderByChild("adminEmail").equalTo(email).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                progressBar.setVisibility(View.GONE);
                boolean otpValid = false;
                String errorMessage = "Қате OTP коды";

                Log.d(TAG, "Найдено OTP записей: " + dataSnapshot.getChildrenCount());

                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        OTPSession otpSession = snapshot.getValue(OTPSession.class);
                        if (otpSession != null) {
                            Log.d(TAG, "Проверяем OTP: " + otpSession.getCode() +
                                    ", used: " + otpSession.isUsed() +
                                    ", expires: " + otpSession.getExpiresAt() +
                                    ", current: " + System.currentTimeMillis());

                            // Проверяем все условия
                            if (otpSession.isUsed()) {
                                errorMessage = "Бұл OTP бұрын қолданылған";
                                Log.d(TAG, "OTP уже использован");
                            } else if (System.currentTimeMillis() > otpSession.getExpiresAt()) {
                                errorMessage = "OTP мерзімі біткен";
                                Log.d(TAG, "OTP истек");
                            } else if (otpSession.getCode().equals(enteredOTP)) {
                                // OTP валиден!
                                otpValid = true;
                                Log.d(TAG, "OTP валиден! Входим в систему");

                                // Помечаем OTP как использованный
                                snapshot.getRef().child("used").setValue(true);

                                // Останавливаем таймер
                                if (countDownTimer != null) {
                                    countDownTimer.cancel();
                                }

                                // Переходим в админскую панель
                                Intent intent = new Intent(AdminLoginActivity.this, AdminMainActivity.class);
                                intent.putExtra("admin_email", email);
                                startActivity(intent);
                                finish();
                                break;
                            } else {
                                Log.d(TAG, "Код не совпадает: " + otpSession.getCode() + " vs " + enteredOTP);
                            }
                        }
                    }
                } else {
                    errorMessage = "Бұл email үшін OTP табылмады";
                    Log.d(TAG, "OTP не найден для email: " + email);
                }

                if (!otpValid) {
                    otpLayout.setError(errorMessage);
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Кіру");
                    Log.d(TAG, "OTP проверка не пройдена: " + errorMessage);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                btnLogin.setText("Кіру");
                Toast.makeText(AdminLoginActivity.this,
                        "OTP тексеру кезінде қате", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Ошибка проверки OTP: " + databaseError.getMessage());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}