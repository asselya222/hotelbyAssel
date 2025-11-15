package com.example.hotelbyassel;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.google.firebase.database.*;
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator;
import java.util.ArrayList;
import java.util.List;

public class RoomDetailsActivity1 extends AppCompatActivity {

    private ViewPager2 viewPager;
    private DotsIndicator dotsIndicator;
    private TextView tvName, tvAddress, tvDetails, tvPrice, tvReviews;
    private TextView tvBedrooms, tvSize, tvFloor, tvContact, tvAmenities, tvMaxGuests;
    private TextView tvRoomRating, tvRoomType, tvAdminNotes; // Новые поля
    private Button btnBook;

    private DatabaseReference roomsRef;
    private String roomId;
    private Room room;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        initializeViews();
        setupFirebase();
        loadRoomDetails();
        setupBookButton();
    }

    private void initializeViews() {
        viewPager = findViewById(R.id.viewPagerImages);
        dotsIndicator = findViewById(R.id.dotsIndicator);
        tvName = findViewById(R.id.tvName);
        tvAddress = findViewById(R.id.tvAddress);
        tvDetails = findViewById(R.id.tvDetails);
        tvPrice = findViewById(R.id.tvPrice);
        tvReviews = findViewById(R.id.tvReviews);
        tvBedrooms = findViewById(R.id.tvBedrooms);
        tvSize = findViewById(R.id.tvSize);
        tvFloor = findViewById(R.id.tvFloor);
        tvContact = findViewById(R.id.tvContact);
        tvAmenities = findViewById(R.id.tvAmenities);
        tvMaxGuests = findViewById(R.id.tvMaxGuests);
        btnBook = findViewById(R.id.btnBookNow);

        // Новые поля для рейтинга
        tvRoomRating = findViewById(R.id.tvRoomRating);
        tvRoomType = findViewById(R.id.tvRoomType);
        tvAdminNotes = findViewById(R.id.tvAdminNotes);
    }

    private void setupFirebase() {
        roomId = getIntent().getStringExtra("roomId");
        if (roomId == null) {
            Toast.makeText(this, "Бөлме табылмады", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        roomsRef = FirebaseDatabase.getInstance().getReference("rooms");
    }

    private void loadRoomDetails() {
        roomsRef.child(roomId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                room = s.getValue(Room.class);
                if (room == null) {
                    Toast.makeText(RoomDetailsActivity1.this, "Бөлме деректері табылмады", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                room.setId(s.getKey());
                updateUI();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(RoomDetailsActivity1.this, "Деректерді жүктеу сәтсіз: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        tvName.setText(room.getName());
        tvAddress.setText("Астана, Қазақстан");
        tvDetails.setText(room.getDescription());
        tvPrice.setText("$" + (int) room.getPrice());

        // Отображаем рейтинг
        if (room.getRating() > 0) {
            String ratingText = String.format("★ %.1f", room.getRating());
            if (room.getReviewCount() > 0) {
                ratingText += String.format(" (%d пікір)", room.getReviewCount());
            }
            tvRoomRating.setText(ratingText);
            tvRoomRating.setVisibility(View.VISIBLE);
        } else {
            tvRoomRating.setVisibility(View.GONE);
        }

        // Отображаем тип комнаты
        tvRoomType.setText("Түрі: " + (room.getType() != null ? room.getType() : "Стандарт"));

        // Админские заметки (можно скрыть для обычных пользователей)
        if (room.getAdminNotes() != null && !room.getAdminNotes().isEmpty()) {
            tvAdminNotes.setText("Ескерту: " + room.getAdminNotes());
            tvAdminNotes.setVisibility(View.VISIBLE);
        } else {
            tvAdminNotes.setVisibility(View.GONE);
        }

        tvReviews.setText("4.7  ★★★★☆  1344");

        // Новая информация о комнате
        tvBedrooms.setText(room.getBedrooms() + " жұмақ");
        tvSize.setText(room.getSize());
        tvFloor.setText(room.getFloor() + " қабат");
        tvContact.setText(room.getContactInfo());
        tvMaxGuests.setText("Ең көп: " + room.getMaxGuests() + " адам");

        // Отображаем удобства
        if (room.getAmenities() != null && !room.getAmenities().isEmpty()) {
            tvAmenities.setText(String.join(", ", room.getAmenities()));
        } else {
            tvAmenities.setText("Қолайлылықтар жоқ");
        }

        // Настраиваем ViewPager с изображениями
        if (room.getImages() != null && !room.getImages().isEmpty()) {
            ImagePagerAdapter adapter = new ImagePagerAdapter(room.getImages());
            viewPager.setAdapter(adapter);
            dotsIndicator.setViewPager2(viewPager);
        } else {
            // Если изображений нет, используем основное изображение
            List<String> defaultImages = new ArrayList<>();
            if (room.getImageUrl() != null) {
                defaultImages.add(room.getImageUrl());
            }
            ImagePagerAdapter adapter = new ImagePagerAdapter(defaultImages);
            viewPager.setAdapter(adapter);
            dotsIndicator.setViewPager2(viewPager);
        }
    }

    private void setupBookButton() {
        btnBook.setOnClickListener(v -> {
            if (room != null && room.isAvailable()) {
                Intent i = new Intent(RoomDetailsActivity1.this, BookingActivity1.class);
                i.putExtra("roomId", roomId);
                i.putExtra("roomPrice", room.getPrice());
                i.putExtra("roomName", room.getName());
                startActivity(i);
            } else {
                Toast.makeText(this, "Бұл бөлме әлдеқадан брондалған", Toast.LENGTH_SHORT).show();
            }
        });
    }
}