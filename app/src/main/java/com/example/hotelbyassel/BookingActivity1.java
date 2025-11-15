package com.example.hotelbyassel;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BookingActivity1 extends AppCompatActivity {

    private TextView tvCheckIn, tvCheckOut, tvAdultsCount, tvChildrenCount, tvTotalPrice;
    private TextView tvRoomName, tvRoomType, tvBasePrice, tvNights, tvAdditionalServices;
    private Button btnAdultsMinus, btnAdultsPlus, btnChildrenMinus, btnChildrenPlus, btnConfirmBooking;
    private LinearLayout servicesLayout;

    private Calendar checkInDate, checkOutDate;
    private int adultsCount = 1;
    private int childrenCount = 0;
    private double basePrice = 0;
    private double additionalServicesPrice = 0;
    private int nights = 0;

    private String roomId;
    private String roomName;
    private String roomType;

    private Map<String, Double> servicesPrices = new HashMap<>();
    private Map<String, CheckBox> servicesCheckboxes = new HashMap<>();

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
    private DatabaseReference bookingsRef, roomsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking1);

        // Firebase инициализация
        bookingsRef = FirebaseDatabase.getInstance().getReference("bookings");
        roomsRef = FirebaseDatabase.getInstance().getReference("Rooms");

        // Получаем данные из интента
        roomId = getIntent().getStringExtra("roomId");
        basePrice = getIntent().getDoubleExtra("roomPrice", 0);

        initViews();
        setupToolbar();
        setupDatePickers();
        setupGuestControls();
        setupServices();
        loadRoomDetails();
        updatePrice();

        btnConfirmBooking.setOnClickListener(v -> confirmBooking());
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Брондау");
        }

        tvCheckIn = findViewById(R.id.tvCheckIn);
        tvCheckOut = findViewById(R.id.tvCheckOut);
        tvAdultsCount = findViewById(R.id.tvAdultsCount);
        tvChildrenCount = findViewById(R.id.tvChildrenCount);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvRoomName = findViewById(R.id.tvRoomName);
        tvRoomType = findViewById(R.id.tvRoomType);
        tvBasePrice = findViewById(R.id.tvBasePrice);
        tvNights = findViewById(R.id.tvNights);
        tvAdditionalServices = findViewById(R.id.tvAdditionalServices);

        btnAdultsMinus = findViewById(R.id.btnAdultsMinus);
        btnAdultsPlus = findViewById(R.id.btnAdultsPlus);
        btnChildrenMinus = findViewById(R.id.btnChildrenMinus);
        btnChildrenPlus = findViewById(R.id.btnChildrenPlus);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        servicesLayout = findViewById(R.id.servicesLayout);

        checkInDate = Calendar.getInstance();
        checkOutDate = Calendar.getInstance();
        checkOutDate.add(Calendar.DAY_OF_MONTH, 1);

        updateDateViews();
        updateGuestViews();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupDatePickers() {
        tvCheckIn.setOnClickListener(v -> showDatePicker(true));
        tvCheckOut.setOnClickListener(v -> showDatePicker(false));
    }

    private void showDatePicker(final boolean isCheckIn) {
        Calendar currentDate = isCheckIn ? checkInDate : checkOutDate;

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);

                    if (isCheckIn) {
                        checkInDate = selectedDate;
                        if (checkInDate.after(checkOutDate)) {
                            checkOutDate = (Calendar) checkInDate.clone();
                            checkOutDate.add(Calendar.DAY_OF_MONTH, 1);
                        }
                    } else {
                        checkOutDate = selectedDate;
                        if (checkOutDate.before(checkInDate)) {
                            checkInDate = (Calendar) checkOutDate.clone();
                            checkInDate.add(Calendar.DAY_OF_MONTH, -1);
                        }
                    }

                    updateDateViews();
                    checkDateAvailability();
                    updatePrice();
                },
                currentDate.get(Calendar.YEAR),
                currentDate.get(Calendar.MONTH),
                currentDate.get(Calendar.DAY_OF_MONTH)
        );

        if (isCheckIn) {
            datePicker.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        } else {
            datePicker.getDatePicker().setMinDate(checkInDate.getTimeInMillis() + (24 * 60 * 60 * 1000));
        }

        datePicker.show();
    }

    private void setupGuestControls() {
        btnAdultsMinus.setOnClickListener(v -> {
            if (adultsCount > 1) {
                adultsCount--;
                updateGuestViews();
                updatePrice();
            }
        });

        btnAdultsPlus.setOnClickListener(v -> {
            if (adultsCount < 10) {
                adultsCount++;
                updateGuestViews();
                updatePrice();
            }
        });

        btnChildrenMinus.setOnClickListener(v -> {
            if (childrenCount > 0) {
                childrenCount--;
                updateGuestViews();
                updatePrice();
            }
        });

        btnChildrenPlus.setOnClickListener(v -> {
            if (childrenCount < 10) {
                childrenCount++;
                updateGuestViews();
                updatePrice();
            }
        });
    }

    private void setupServices() {
        servicesPrices.put("Тәрелке", 15.0);
        servicesPrices.put("Қосымша сүлгі", 10.0);
        servicesPrices.put("Ақық ас", 45.0);
        servicesPrices.put("Шай құралдары", 20.0);
        servicesPrices.put("Қосымша халат", 12.0);
        servicesPrices.put("Түнгі ас", 35.0);
        servicesPrices.put("SPA қызметі", 80.0);
        servicesPrices.put("Трансфер", 25.0);

        for (Map.Entry<String, Double> entry : servicesPrices.entrySet()) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(String.format("%s - $%.2f", entry.getKey(), entry.getValue()));
            checkBox.setTextColor(getColor(R.color.text_primary));
            checkBox.setTextSize(16);
            checkBox.setPadding(0, 16, 0, 16);

            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                updatePrice();
            });

            servicesLayout.addView(checkBox);
            servicesCheckboxes.put(entry.getKey(), checkBox);
        }
    }

    private void loadRoomDetails() {
        if (roomId != null) {
            roomsRef.child(roomId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        Room room = dataSnapshot.getValue(Room.class);
                        if (room != null) {
                            roomName = room.getName();
                            roomType = room.getType();
                            tvRoomName.setText(roomName);
                            tvRoomType.setText(roomType);
                        }
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Toast.makeText(BookingActivity1.this, "Бөлме мәліметтерін жүктеу қатесі", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void checkDateAvailability() {
        if (checkInDate == null || checkOutDate == null) return;

        bookingsRef.orderByChild("roomId").equalTo(roomId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Booking booking = snapshot.getValue(Booking.class);
                            if (booking != null && ("confirmed".equals(booking.getStatus()) || "pending".equals(booking.getStatus()))) {
                                if (isDateOverlap(booking.getCheckInDate(), booking.getCheckOutDate())) {
                                    Toast.makeText(BookingActivity1.this,
                                            "Таңдалған күндер бос емес. Басқа күндерді таңдаңыз.",
                                            Toast.LENGTH_LONG).show();
                                    btnConfirmBooking.setEnabled(false);
                                    return;
                                }
                            }
                        }
                        btnConfirmBooking.setEnabled(true);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(BookingActivity1.this, "Күндерді тексеру қатесі", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private boolean isDateOverlap(String bookedCheckIn, String bookedCheckOut) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
            Calendar bookedIn = Calendar.getInstance();
            bookedIn.setTime(format.parse(bookedCheckIn));

            Calendar bookedOut = Calendar.getInstance();
            bookedOut.setTime(format.parse(bookedCheckOut));

            return (checkInDate.before(bookedOut) && checkOutDate.after(bookedIn));
        } catch (Exception e) {
            return false;
        }
    }

    private void updateDateViews() {
        tvCheckIn.setText(dateFormat.format(checkInDate.getTime()));
        tvCheckOut.setText(dateFormat.format(checkOutDate.getTime()));

        long diff = checkOutDate.getTimeInMillis() - checkInDate.getTimeInMillis();
        nights = (int) (diff / (24 * 60 * 60 * 1000));
        tvNights.setText(nights + " түн");
    }

    private void updateGuestViews() {
        tvAdultsCount.setText(String.valueOf(adultsCount));
        tvChildrenCount.setText(String.valueOf(childrenCount));
    }

    private void updatePrice() {
        double total = basePrice * nights;

        int totalGuests = adultsCount + childrenCount;
        if (totalGuests > 2) {
            total += (totalGuests - 2) * 20 * nights;
        }

        if (childrenCount > 0) {
            total += childrenCount * 10 * nights;
        }

        additionalServicesPrice = 0;
        List<String> selectedServices = new ArrayList<>();

        for (Map.Entry<String, CheckBox> entry : servicesCheckboxes.entrySet()) {
            if (entry.getValue().isChecked()) {
                additionalServicesPrice += servicesPrices.get(entry.getKey());
                selectedServices.add(entry.getKey());
            }
        }

        total += additionalServicesPrice;

        tvBasePrice.setText(String.format("$%.2f", basePrice * nights));
        tvAdditionalServices.setText(String.format("$%.2f", additionalServicesPrice));
        tvTotalPrice.setText(String.format("$%.2f", total));

        if (!selectedServices.isEmpty()) {
            tvAdditionalServices.setText(String.format("$%.2f (%s)", additionalServicesPrice,
                    String.join(", ", selectedServices)));
        }
    }

    private void confirmBooking() {
        if (nights <= 0) {
            Toast.makeText(this, "Күндерді дұрыс таңдаңыз", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String bookingId = bookingsRef.push().getKey();

        List<String> selectedServices = new ArrayList<>();
        for (Map.Entry<String, CheckBox> entry : servicesCheckboxes.entrySet()) {
            if (entry.getValue().isChecked()) {
                selectedServices.add(entry.getKey());
            }
        }

        double totalPrice = basePrice * nights + additionalServicesPrice;

        // ВАЖНО: статус "pending" вместо "confirmed"
        Booking booking = new Booking(
                bookingId,
                userId,
                roomId,
                roomName,
                dateFormat.format(checkInDate.getTime()),
                dateFormat.format(checkOutDate.getTime()),
                nights,
                adultsCount,
                childrenCount,
                basePrice * nights,
                additionalServicesPrice,
                totalPrice,
                selectedServices,
                "pending", // Статус ожидания подтверждения
                "credit_card",
                new SimpleDateFormat("dd MMMM yyyy HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime()),
                "+7-775-743-3081",
                ""
        );

        bookingsRef.child(bookingId).setValue(booking)
                .addOnSuccessListener(aVoid -> {
                    showBookingConfirmation(booking);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Брондау сәтсіз аяқталды: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showBookingConfirmation(Booking booking) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Брондау сәтті жіберілді!")
                .setMessage(String.format(
                        "Сіздің брондауыңыз сәтті жіберілді!\n\n" +
                                "Бөлме: %s\n" +
                                "Кіру: %s\n" +
                                "Шығу: %s\n" +
                                "Түн саны: %d\n" +
                                "Жалпы баға: $%.2f\n\n" +
                                "СТАТУС: ӘКІМШІ РАСТАУЫН КҮТУДЕ\n" +
                                "Брондау статусы 'Тарих' бөлімінде қолжетімді болады.",
                        booking.getRoomName(),
                        booking.getCheckInDate(),
                        booking.getCheckOutDate(),
                        booking.getNights(),
                        booking.getTotalPrice()
                ))
                .setPositiveButton("Түсіндім", (dialog, which) -> {
                    finish();
                })
                .setCancelable(false)
                .show();
    }
}