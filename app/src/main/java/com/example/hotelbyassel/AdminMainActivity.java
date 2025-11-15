package com.example.hotelbyassel;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class AdminMainActivity extends AppCompatActivity {

    private TextView tvAdminEmail;
    private CardView cvUserManagement, cvBookingManagement, cvRoomManagement;
    private CardView cvBroadcasts, cvReports, cvBannerManagement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        initViews();
        setupClickListeners();

        String adminEmail = getIntent().getStringExtra("admin_email");
        if (adminEmail != null) {
            tvAdminEmail.setText("Әкімші: " + adminEmail);
        }
    }

    private void initViews() {
        tvAdminEmail = findViewById(R.id.tvAdminEmail);
        cvUserManagement = findViewById(R.id.cvUserManagement);
        cvBookingManagement = findViewById(R.id.cvBookingManagement);
        cvRoomManagement = findViewById(R.id.cvRoomManagement);
        cvBroadcasts = findViewById(R.id.cvBroadcasts);
        cvReports = findViewById(R.id.cvReports);
        cvBannerManagement = findViewById(R.id.cvBannerManagement);
    }

    private void setupClickListeners() {
        cvUserManagement.setOnClickListener(v -> {
            Intent intent = new Intent(AdminMainActivity.this, UserManagementActivity.class);
            startActivity(intent);
        });

        cvBookingManagement.setOnClickListener(v -> {
            Intent intent = new Intent(AdminMainActivity.this, AdminActivity.class);
            startActivity(intent);
        });

        cvRoomManagement.setOnClickListener(v -> {
            Intent intent = new Intent(AdminMainActivity.this, RoomManagementActivity.class);
            startActivity(intent);
        });

        cvBroadcasts.setOnClickListener(v -> {
            Intent intent = new Intent(AdminMainActivity.this, BroadcastActivity.class);
            startActivity(intent);
        });

        cvReports.setOnClickListener(v -> {
            Intent intent = new Intent(AdminMainActivity.this, ReportsActivity.class);
            startActivity(intent);
        });

        // Новая кнопка для управления баннерами
        cvBannerManagement.setOnClickListener(v -> {
            Intent intent = new Intent(AdminMainActivity.this, NewsBannerManagementActivity.class);
            startActivity(intent);
        });
    }
}