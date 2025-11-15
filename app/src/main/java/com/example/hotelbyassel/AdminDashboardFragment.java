package com.example.hotelbyassel;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.google.firebase.database.*;

public class AdminDashboardFragment extends Fragment {

    private TextView tvTotalBookings, tvPendingBookings, tvConfirmedBookings, tvTotalRevenue;
    private DatabaseReference bookingsRef;

    public AdminDashboardFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_dashboard, container, false);

        initViews(view);
        setupFirebase();
        loadDashboardData();

        return view;
    }

    private void initViews(View view) {
        tvTotalBookings = view.findViewById(R.id.tvTotalBookings);
        tvPendingBookings = view.findViewById(R.id.tvPendingBookings);
        tvConfirmedBookings = view.findViewById(R.id.tvConfirmedBookings);
        tvTotalRevenue = view.findViewById(R.id.tvTotalRevenue);

        bookingsRef = FirebaseDatabase.getInstance().getReference("multi_bookings");
    }

    private void setupFirebase() {
        // Здесь можно добавить слушателей для реального времени
    }

    private void loadDashboardData() {
        bookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int totalBookings = 0;
                int pendingBookings = 0;
                int confirmedBookings = 0;
                double totalRevenue = 0;

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    totalBookings++;
                    Booking booking = snapshot.getValue(Booking.class);
                    if (booking != null) {
                        if ("pending".equals(booking.getStatus())) {
                            pendingBookings++;
                        } else if ("confirmed".equals(booking.getStatus())) {
                            confirmedBookings++;
                            totalRevenue += booking.getTotalPrice();
                        }
                    }
                }

                tvTotalBookings.setText(String.valueOf(totalBookings));
                tvPendingBookings.setText(String.valueOf(pendingBookings));
                tvConfirmedBookings.setText(String.valueOf(confirmedBookings));
                tvTotalRevenue.setText(String.format("%.0f тг", totalRevenue));
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Обработка ошибки
            }
        });
    }
}