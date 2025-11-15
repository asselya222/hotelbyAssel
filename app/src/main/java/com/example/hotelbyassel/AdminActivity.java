package com.example.hotelbyassel;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView recyclerViewBookings;
    private AdminBookingAdapter adminBookingAdapter;
    private List<Booking> bookingList;
    private DatabaseReference bookingsRef;
    private TextView tvAdminEmail;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        initViews();
        setupRecyclerView();
        loadBookings();

        String adminEmail = getIntent().getStringExtra("admin_email");
        if (adminEmail != null) {
            tvAdminEmail.setText("Әкімші: " + adminEmail);
        }
    }

    private void initViews() {
        recyclerViewBookings = findViewById(R.id.recyclerViewBookings);
        tvAdminEmail = findViewById(R.id.tvAdminEmail);
        progressBar = findViewById(R.id.progressBar);

        bookingList = new ArrayList<>();
        bookingsRef = FirebaseDatabase.getInstance().getReference("bookings");
    }

    private void setupRecyclerView() {
        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
        adminBookingAdapter = new AdminBookingAdapter(bookingList, new AdminBookingAdapter.OnBookingActionListener() {
            @Override
            public void onConfirmBooking(Booking booking) {
                updateBookingStatus(booking, "confirmed");
            }

            @Override
            public void onCancelBooking(Booking booking) {
                updateBookingStatus(booking, "cancelled");
            }
        });
        recyclerViewBookings.setAdapter(adminBookingAdapter);
    }

    private void loadBookings() {
        progressBar.setVisibility(View.VISIBLE);

        bookingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                bookingList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Booking booking = snapshot.getValue(Booking.class);
                    if (booking != null) {
                        bookingList.add(booking);
                    }
                }

                // Сортировка по дате (новые сначала)
                Collections.sort(bookingList, (b1, b2) ->
                        b2.getBookingDate().compareTo(b1.getBookingDate()));

                adminBookingAdapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminActivity.this,
                        "Брондарды жүктеу кезінде қате: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateBookingStatus(Booking booking, String status) {
        if (booking == null || booking.getId() == null) {
            Toast.makeText(this, "Брон деректері жүктелмеді", Toast.LENGTH_SHORT).show();
            return;
        }

        bookingsRef.child(booking.getId()).child("status").setValue(status)
                .addOnSuccessListener(aVoid -> {
                    String message = "";
                    switch (status) {
                        case "confirmed":
                            message = "Брон расталды";
                            break;
                        case "cancelled":
                            message = "Брон бас тартылды";
                            break;
                    }
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

                    // Обновляем список после изменения статуса
                    loadBookings();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            "Статусты жаңарту кезінде қате: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}