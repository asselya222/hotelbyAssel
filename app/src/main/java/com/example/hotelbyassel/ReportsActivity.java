package com.example.hotelbyassel;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ReportsActivity extends AppCompatActivity {

    private TextView tvTotalRevenue, tvTotalBookings, tvConfirmedBookings, tvPendingBookings;
    private TextView tvMonthlyRevenue, tvMostPopularRoom, tvReportDate;
    private ProgressBar progressBar;
    private DatabaseReference bookingsRef, roomsRef;
    private Button btnGenerateReport, btnExportReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        initViews();
        setupClickListeners();
        loadReportData();
    }

    private void initViews() {
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvTotalBookings = findViewById(R.id.tvTotalBookings);
        tvConfirmedBookings = findViewById(R.id.tvConfirmedBookings);
        tvPendingBookings = findViewById(R.id.tvPendingBookings);
        tvMonthlyRevenue = findViewById(R.id.tvMonthlyRevenue);
        tvMostPopularRoom = findViewById(R.id.tvMostPopularRoom);
        tvReportDate = findViewById(R.id.tvReportDate);
        progressBar = findViewById(R.id.progressBar);
        btnGenerateReport = findViewById(R.id.btnGenerateReport);
        btnExportReport = findViewById(R.id.btnExportReport);

        bookingsRef = FirebaseDatabase.getInstance().getReference("bookings");
        roomsRef = FirebaseDatabase.getInstance().getReference("rooms");

        // Устанавливаем текущую дату
        String currentDate = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
        tvReportDate.setText("Есеп күні: " + currentDate);
    }

    private void setupClickListeners() {
        btnGenerateReport.setOnClickListener(v -> loadReportData());

        btnExportReport.setOnClickListener(v -> {
            // Здесь можно реализовать экспорт отчета в PDF или Excel
            Toast.makeText(this, "Экспорт функциясы жасалу үстінде", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadReportData() {
        progressBar.setVisibility(View.VISIBLE);

        bookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                double totalRevenue = 0;
                int totalBookings = 0;
                int confirmedBookings = 0;
                int pendingBookings = 0;
                double monthlyRevenue = 0;
                Map<String, Integer> roomBookingsCount = new HashMap<>();

                // Текущий месяц для расчета месячного дохода
                Calendar cal = Calendar.getInstance();
                int currentMonth = cal.get(Calendar.MONTH);
                int currentYear = cal.get(Calendar.YEAR);

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Booking booking = snapshot.getValue(Booking.class);
                    if (booking != null) {
                        totalBookings++;

                        // Статистика по статусам
                        if ("confirmed".equals(booking.getStatus())) {
                            confirmedBookings++;
                            totalRevenue += booking.getTotalPrice();

                            // Подсчет бронирований по комнатам
                            if (booking.getRoomName() != null) {
                                String roomName = booking.getRoomName();
                                roomBookingsCount.put(roomName,
                                        roomBookingsCount.getOrDefault(roomName, 0) + 1);
                            }

                            // Доход за текущий месяц
                            if (booking.getBookingDate() != null) {
                                try {
                                    Date bookingDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                            .parse(booking.getBookingDate());
                                    Calendar bookingCal = Calendar.getInstance();
                                    bookingCal.setTime(bookingDate);

                                    if (bookingCal.get(Calendar.MONTH) == currentMonth &&
                                            bookingCal.get(Calendar.YEAR) == currentYear) {
                                        monthlyRevenue += booking.getTotalPrice();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        } else if ("pending".equals(booking.getStatus())) {
                            pendingBookings++;
                        }
                    }
                }

                // Находим самую популярную комнату
                String mostPopularRoom = findMostPopularRoom(roomBookingsCount);

                // Обновляем UI
                updateUI(totalRevenue, totalBookings, confirmedBookings, pendingBookings,
                        monthlyRevenue, mostPopularRoom);

                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ReportsActivity.this,
                        "Есепті жүктеу кезінде қате: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String findMostPopularRoom(Map<String, Integer> roomBookingsCount) {
        if (roomBookingsCount.isEmpty()) {
            return "Деректер жоқ";
        }

        String mostPopular = "";
        int maxBookings = 0;

        for (Map.Entry<String, Integer> entry : roomBookingsCount.entrySet()) {
            if (entry.getValue() > maxBookings) {
                maxBookings = entry.getValue();
                mostPopular = entry.getKey();
            }
        }

        return mostPopular + " (" + maxBookings + " брон)";
    }

    private void updateUI(double totalRevenue, int totalBookings, int confirmedBookings,
                          int pendingBookings, double monthlyRevenue, String mostPopularRoom) {
        tvTotalRevenue.setText(String.format("%,.0f тг", totalRevenue));
        tvTotalBookings.setText(String.valueOf(totalBookings));
        tvConfirmedBookings.setText(String.valueOf(confirmedBookings));
        tvPendingBookings.setText(String.valueOf(pendingBookings));
        tvMonthlyRevenue.setText(String.format("%,.0f тг", monthlyRevenue));
        tvMostPopularRoom.setText(mostPopularRoom);
    }
}