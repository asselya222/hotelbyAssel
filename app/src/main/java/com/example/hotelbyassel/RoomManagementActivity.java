package com.example.hotelbyassel;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.database.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RoomManagementActivity extends AppCompatActivity {

    private RecyclerView recyclerViewRooms;
    private AdminRoomAdapter roomAdapter;
    private List<Room> roomList;
    private DatabaseReference roomsRef;
    private ProgressBar progressBar;
    private Button btnAddRoom;
    private TextView tvEmptyState;

    // Для загрузки изображения
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri selectedImageUri;
    private ImageView ivRoomImage;
    private String currentEditingRoomId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_management);

        initViews();
        setupRecyclerView();
        loadRooms();
    }

    private void initViews() {
        recyclerViewRooms = findViewById(R.id.recyclerViewRooms);
        progressBar = findViewById(R.id.progressBar);
        btnAddRoom = findViewById(R.id.btnAddRoom);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        roomList = new ArrayList<>();
        roomsRef = FirebaseDatabase.getInstance().getReference("rooms");

        btnAddRoom.setOnClickListener(v -> showAddRoomDialog());
    }

    private void setupRecyclerView() {
        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));
        roomAdapter = new AdminRoomAdapter(roomList, new AdminRoomAdapter.OnRoomActionListener() {
            @Override
            public void onEditRoom(Room room) {
                showEditRoomDialog(room);
            }

            @Override
            public void onToggleVisibility(Room room, boolean isVisible) {
                updateRoomVisibility(room, isVisible);
            }

            @Override
            public void onDeleteRoom(Room room) {
                showDeleteConfirmationDialog(room);
            }
        });
        recyclerViewRooms.setAdapter(roomAdapter);
    }

    private void loadRooms() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        roomsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                roomList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Room room = snapshot.getValue(Room.class);
                    if (room != null) {
                        room.setRoomId(snapshot.getKey());
                        roomList.add(room);
                    }
                }

                roomAdapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);

                if (roomList.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(RoomManagementActivity.this,
                        "Бөлмелерді жүктеу кезінде қате: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddRoomDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Жаңа бөлме қосу");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_room_edit, null);
        builder.setView(dialogView);

        // Находим все View
        EditText etRoomName = dialogView.findViewById(R.id.etRoomName);
        EditText etRoomDescription = dialogView.findViewById(R.id.etRoomDescription);
        EditText etRoomPrice = dialogView.findViewById(R.id.etRoomPrice);
        EditText etRoomCapacity = dialogView.findViewById(R.id.etRoomCapacity);
        EditText etRoomAmenities = dialogView.findViewById(R.id.etRoomAmenities);
        EditText etRoomRating = dialogView.findViewById(R.id.etRoomRating);
        EditText etAdminNotes = dialogView.findViewById(R.id.etAdminNotes);
        Spinner spinnerRoomType = dialogView.findViewById(R.id.spinnerRoomType);
        Switch switchVisible = dialogView.findViewById(R.id.switchVisible);
        Switch switchFeatured = dialogView.findViewById(R.id.switchFeatured);
        Button btnUploadImage = dialogView.findViewById(R.id.btnUploadImage);
        ivRoomImage = dialogView.findViewById(R.id.ivRoomImage);

        // Настройка спиннера типов комнат
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.room_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRoomType.setAdapter(adapter);

        // Сброс выбранного изображения
        selectedImageUri = null;
        ivRoomImage.setImageResource(android.R.color.transparent);
        currentEditingRoomId = null;

        btnUploadImage.setOnClickListener(v -> openImageChooser());

        builder.setPositiveButton("Қосу", (dialog, which) -> {
            String name = etRoomName.getText().toString().trim();
            String description = etRoomDescription.getText().toString().trim();
            String priceStr = etRoomPrice.getText().toString().trim();
            String capacityStr = etRoomCapacity.getText().toString().trim();
            String amenities = etRoomAmenities.getText().toString().trim();
            String ratingStr = etRoomRating.getText().toString().trim();
            String adminNotes = etAdminNotes.getText().toString().trim();
            String roomType = spinnerRoomType.getSelectedItem().toString();
            boolean isVisible = switchVisible.isChecked();
            boolean isFeatured = switchFeatured.isChecked();

            if (validateRoomInput(name, description, priceStr, capacityStr, ratingStr)) {
                double price = Double.parseDouble(priceStr);
                int capacity = Integer.parseInt(capacityStr);
                double rating = Double.parseDouble(ratingStr);

                // Если изображение выбрано, сначала загружаем его, затем создаем комнату
                if (selectedImageUri != null) {
                    uploadImageAndAddRoom(name, description, price, capacity, amenities,
                            rating, adminNotes, roomType, isVisible, isFeatured);
                } else {
                    // Иначе создаем комнату без изображения
                    addNewRoom(name, description, price, capacity, amenities,
                            rating, adminNotes, roomType, isVisible, isFeatured, null);
                }
            }
        });

        builder.setNegativeButton("Бас тарту", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showEditRoomDialog(Room room) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Бөлмені өңдеу");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_room_edit, null);
        builder.setView(dialogView);

        // Находим все View
        EditText etRoomName = dialogView.findViewById(R.id.etRoomName);
        EditText etRoomDescription = dialogView.findViewById(R.id.etRoomDescription);
        EditText etRoomPrice = dialogView.findViewById(R.id.etRoomPrice);
        EditText etRoomCapacity = dialogView.findViewById(R.id.etRoomCapacity);
        EditText etRoomAmenities = dialogView.findViewById(R.id.etRoomAmenities);
        EditText etRoomRating = dialogView.findViewById(R.id.etRoomRating);
        EditText etAdminNotes = dialogView.findViewById(R.id.etAdminNotes);
        Spinner spinnerRoomType = dialogView.findViewById(R.id.spinnerRoomType);
        Switch switchVisible = dialogView.findViewById(R.id.switchVisible);
        Switch switchFeatured = dialogView.findViewById(R.id.switchFeatured);
        Button btnUploadImage = dialogView.findViewById(R.id.btnUploadImage);
        ivRoomImage = dialogView.findViewById(R.id.ivRoomImage);

        // Заполняем текущими данными
        etRoomName.setText(room.getName());
        etRoomDescription.setText(room.getDescription());
        etRoomPrice.setText(String.valueOf((int) room.getPrice()));
        etRoomCapacity.setText(String.valueOf(room.getCapacity()));
        etRoomAmenities.setText(room.getAmenitiesAsString());
        etRoomRating.setText(String.valueOf(room.getRating()));
        etAdminNotes.setText(room.getAdminNotes());
        switchVisible.setChecked(room.isVisible());
        switchFeatured.setChecked(room.isFeatured());

        // Загружаем изображение комнаты, если оно есть
        if (room.getImageUrl() != null && !room.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(room.getImageUrl())
                    .placeholder(R.drawable.ic_room_placeholder)
                    .into(ivRoomImage);
        } else {
            ivRoomImage.setImageResource(R.drawable.ic_room_placeholder);
        }

        // Настройка спиннера типов комнат
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.room_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRoomType.setAdapter(adapter);

        // Выбираем текущий тип
        if (room.getType() != null) {
            for (int i = 0; i < spinnerRoomType.getCount(); i++) {
                if (spinnerRoomType.getItemAtPosition(i).toString().equals(room.getType())) {
                    spinnerRoomType.setSelection(i);
                    break;
                }
            }
        }

        // Сброс выбранного изображения
        selectedImageUri = null;
        currentEditingRoomId = room.getRoomId();

        btnUploadImage.setOnClickListener(v -> openImageChooser());

        builder.setPositiveButton("Сақтау", (dialog, which) -> {
            String name = etRoomName.getText().toString().trim();
            String description = etRoomDescription.getText().toString().trim();
            String priceStr = etRoomPrice.getText().toString().trim();
            String capacityStr = etRoomCapacity.getText().toString().trim();
            String amenities = etRoomAmenities.getText().toString().trim();
            String ratingStr = etRoomRating.getText().toString().trim();
            String adminNotes = etAdminNotes.getText().toString().trim();
            String roomType = spinnerRoomType.getSelectedItem().toString();
            boolean isVisible = switchVisible.isChecked();
            boolean isFeatured = switchFeatured.isChecked();

            if (validateRoomInput(name, description, priceStr, capacityStr, ratingStr)) {
                double price = Double.parseDouble(priceStr);
                int capacity = Integer.parseInt(capacityStr);
                double rating = Double.parseDouble(ratingStr);

                // Если выбрано новое изображение, загружаем его, затем обновляем комнату
                if (selectedImageUri != null) {
                    uploadImageAndUpdateRoom(room, name, description, price, capacity, amenities,
                            rating, adminNotes, roomType, isVisible, isFeatured);
                } else {
                    // Иначе обновляем комнату без изменения изображения
                    updateRoom(room, name, description, price, capacity, amenities,
                            rating, adminNotes, roomType, isVisible, isFeatured, room.getImageUrl());
                }
            }
        });

        builder.setNegativeButton("Бас тарту", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Суретті таңдаңыз"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            Glide.with(this)
                    .load(selectedImageUri)
                    .placeholder(R.drawable.ic_room_placeholder)
                    .into(ivRoomImage);
        }
    }

    private void uploadImageAndAddRoom(String name, String description, double price, int capacity,
                                       String amenities, double rating, String adminNotes,
                                       String roomType, boolean isVisible, boolean isFeatured) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Сурет жүктелуде...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        new Thread(() -> {
            try {
                String imageUrl = CloudinaryManager.getInstance(this).uploadImage(selectedImageUri);
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    addNewRoom(name, description, price, capacity, amenities, rating, adminNotes,
                            roomType, isVisible, isFeatured, imageUrl);
                });
            } catch (IOException e) {
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Суретті жүктеу сәтсіз аяқталды: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void uploadImageAndUpdateRoom(Room room, String name, String description, double price, int capacity,
                                          String amenities, double rating, String adminNotes,
                                          String roomType, boolean isVisible, boolean isFeatured) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Сурет жүктелуде...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        new Thread(() -> {
            try {
                String imageUrl = CloudinaryManager.getInstance(this).uploadImage(selectedImageUri);
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    updateRoom(room, name, description, price, capacity, amenities, rating, adminNotes,
                            roomType, isVisible, isFeatured, imageUrl);
                });
            } catch (IOException e) {
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Суретті жүктеу сәтсіз аяқталды: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void addNewRoom(String name, String description, double price, int capacity,
                            String amenities, double rating, String adminNotes,
                            String roomType, boolean isVisible, boolean isFeatured, String imageUrl) {
        String roomId = roomsRef.push().getKey();
        if (roomId == null) return;

        Room newRoom = new Room(roomId, name, description, price, isVisible);
        newRoom.setCapacity(capacity);
        newRoom.setAmenitiesFromString(amenities);
        newRoom.setRating(rating);
        newRoom.setAdminNotes(adminNotes);
        newRoom.setType(roomType);
        newRoom.setFeatured(isFeatured);
        newRoom.setReviewCount(0);
        newRoom.setImageUrl(imageUrl); // Устанавливаем URL изображения

        roomsRef.child(roomId).setValue(newRoom)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Бөлме сәтті қосылды", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Қосу кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateRoom(Room room, String name, String description, double price, int capacity,
                            String amenities, double rating, String adminNotes,
                            String roomType, boolean isVisible, boolean isFeatured, String imageUrl) {
        if (room.getRoomId() == null) return;

        room.setName(name);
        room.setDescription(description);
        room.setPrice(price);
        room.setCapacity(capacity);
        room.setAmenitiesFromString(amenities);
        room.setRating(rating);
        room.setAdminNotes(adminNotes);
        room.setType(roomType);
        room.setVisible(isVisible);
        room.setFeatured(isFeatured);
        if (imageUrl != null) {
            room.setImageUrl(imageUrl);
        }

        roomsRef.child(room.getRoomId()).setValue(room)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Бөлме сәтті өңделді", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Өңдеу кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private boolean validateRoomInput(String name, String description, String price,
                                      String capacity, String rating) {
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Бөлме атауын енгізіңіз", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(description)) {
            Toast.makeText(this, "Бөлме сипаттамасын енгізіңіз", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(price)) {
            Toast.makeText(this, "Бағаны енгізіңіз", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(capacity)) {
            Toast.makeText(this, "Сыйымдылықты енгізіңіз", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(rating)) {
            Toast.makeText(this, "Рейтинг енгізіңіз", Toast.LENGTH_SHORT).show();
            return false;
        }

        double ratingValue = Double.parseDouble(rating);
        if (ratingValue < 0 || ratingValue > 5) {
            Toast.makeText(this, "Рейтинг 0-5 аралығында болуы керек", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void updateRoomVisibility(Room room, boolean isVisible) {
        if (room.getRoomId() == null) return;

        roomsRef.child(room.getRoomId()).child("visible").setValue(isVisible)
                .addOnSuccessListener(aVoid -> {
                    String message = isVisible ? "Бөлме көрсетіледі" : "Бөлме жасырылды";
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Күйін өзгерту кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmationDialog(Room room) {
        new AlertDialog.Builder(this)
                .setTitle("Бөлмені жою")
                .setMessage("'" + room.getName() + "' бөлмесін жойғыңыз келе ме? Бұл әрекетті кері қайтару мүмкін емес.")
                .setPositiveButton("Жою", (dialog, which) -> deleteRoom(room))
                .setNegativeButton("Бас тарту", null)
                .show();
    }

    private void deleteRoom(Room room) {
        if (room.getRoomId() == null) return;

        roomsRef.child(room.getRoomId()).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Бөлме сәтті жойылды", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Жою кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}