package com.example.hotelbyassel;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class BroadcastActivity extends AppCompatActivity {

    private EditText etBroadcastSubject, etBroadcastMessage;
    private Button btnSendBroadcast;
    private ProgressBar progressBar;
    private DatabaseReference usersRef, broadcastsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_broadcast);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etBroadcastSubject = findViewById(R.id.etBroadcastSubject);
        etBroadcastMessage = findViewById(R.id.etBroadcastMessage);
        btnSendBroadcast = findViewById(R.id.btnSendBroadcast);
        progressBar = findViewById(R.id.progressBar);

        usersRef = FirebaseDatabase.getInstance().getReference("users");
        broadcastsRef = FirebaseDatabase.getInstance().getReference("broadcasts");
    }

    private void setupClickListeners() {
        btnSendBroadcast.setOnClickListener(v -> sendBroadcast());
    }

    private void sendBroadcast() {
        String subject = etBroadcastSubject.getText().toString().trim();
        String message = etBroadcastMessage.getText().toString().trim();

        if (subject.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "Тақырып пен хабарламаны толтырыңыз", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSendBroadcast.setEnabled(false);

        // Получаем все email пользователей
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<String> userEmails = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null && user.getEmail() != null) {
                        userEmails.add(user.getEmail());
                    }
                }

                // Сохраняем рассылку в базе
                String broadcastId = broadcastsRef.push().getKey();
                Broadcast broadcast = new Broadcast(broadcastId, subject, message, System.currentTimeMillis());

                broadcastsRef.child(broadcastId).setValue(broadcast)
                        .addOnSuccessListener(aVoid -> {
                            // Отправляем email всем пользователям
                            EmailSender.sendBroadcastEmail(userEmails, subject, message);

                            progressBar.setVisibility(View.GONE);
                            btnSendBroadcast.setEnabled(true);
                            Toast.makeText(BroadcastActivity.this,
                                    "Хабарлама " + userEmails.size() + " пайдаланушыға жіберілді",
                                    Toast.LENGTH_LONG).show();

                            etBroadcastSubject.setText("");
                            etBroadcastMessage.setText("");
                        })
                        .addOnFailureListener(e -> {
                            progressBar.setVisibility(View.GONE);
                            btnSendBroadcast.setEnabled(true);
                            Toast.makeText(BroadcastActivity.this,
                                    "Жіберу кезінде қате: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                btnSendBroadcast.setEnabled(true);
                Toast.makeText(BroadcastActivity.this,
                        "Пайдаланушыларды алу кезінде қате: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}