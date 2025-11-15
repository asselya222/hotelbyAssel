package com.example.hotelbyassel;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import org.checkerframework.checker.nullness.qual.NonNull;

import de.hdodenhof.circleimageview.CircleImageView;

public class EditProfileActivity extends AppCompatActivity {

    private static final String TAG = "EditProfileActivity";
    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText etName;
    private Button btnSave, btnChangeAvatar;
    private CircleImageView ivAvatar;
    private FirebaseAuth mAuth;
    private DatabaseReference db;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting EditProfileActivity");

        try {
            setContentView(R.layout.activity_edit_profile);
            initializeFirebase();
            setupToolbar();
            initViews();
            loadProfile();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage(), e);
            showErrorAndFinish("Ошибка создания активности");
        }
    }

    private void initializeFirebase() {
        try {
            mAuth = FirebaseAuth.getInstance();
            db = FirebaseDatabase.getInstance().getReference();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage(), e);
            throw new RuntimeException("Firebase initialization failed");
        }
    }

    private void setupToolbar() {
        try {
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);

            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Редактирование профиля");
                getSupportActionBar().setDisplayShowHomeEnabled(true);
            }

            toolbar.setNavigationOnClickListener(v -> onBackPressed());

        } catch (Exception e) {
            Log.e(TAG, "Error setting up toolbar: " + e.getMessage(), e);
        }
    }

    private void initViews() {
        try {
            etName = findViewById(R.id.etName);
            btnSave = findViewById(R.id.btnSave);
            btnChangeAvatar = findViewById(R.id.btnChangeAvatar);
            ivAvatar = findViewById(R.id.ivAvatar);

            if (etName == null || btnSave == null || btnChangeAvatar == null || ivAvatar == null) {
                throw new IllegalStateException("One or more views not found in layout");
            }

            setupClickListeners();
            Log.d(TAG, "All views initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
            showErrorAndFinish("Ошибка инициализации интерфейса");
        }
    }

    private void setupClickListeners() {
        btnChangeAvatar.setOnClickListener(v -> openImageChooser());
        btnSave.setOnClickListener(v -> updateProfile());
    }

    private void openImageChooser() {
        try {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Выберите изображение"), PICK_IMAGE_REQUEST);
        } catch (Exception e) {
            Log.e(TAG, "Error opening image chooser: " + e.getMessage(), e);
            showSnackbar("Ошибка выбора изображения");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            try {
                Glide.with(this)
                        .load(selectedImageUri)
                        .circleCrop()
                        .placeholder(R.drawable.ic_profile_placeholder)
                        .into(ivAvatar);
                showSnackbar("Изображение выбрано");
            } catch (Exception e) {
                Log.e(TAG, "Error loading selected image: " + e.getMessage(), e);
                showSnackbar("Ошибка загрузки изображения");
            }
        }
    }

    private void loadProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            showErrorAndFinish("Пользователь не авторизован");
            return;
        }

        String userId = currentUser.getUid();
        db.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                try {
                    if (dataSnapshot.exists()) {
                        String currentName = dataSnapshot.child("name").getValue(String.class);
                        if (currentName == null) {
                            currentName = dataSnapshot.child("user").getValue(String.class);
                        }
                        etName.setText(currentName != null ? currentName : "");

                        // Load avatar
                        String avatarUrl = dataSnapshot.child("avatarUrl").getValue(String.class);
                        if (avatarUrl != null && !avatarUrl.isEmpty()) {
                            Glide.with(EditProfileActivity.this)
                                    .load(avatarUrl)
                                    .circleCrop()
                                    .placeholder(R.drawable.ic_profile_placeholder)
                                    .into(ivAvatar);
                        }
                    } else {
                        showSnackbar("Профиль не найден, создаем новый");
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error processing profile data: " + e.getMessage(), e);
                    showSnackbar("Ошибка загрузки профиля");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Database error in loadProfile: " + databaseError.getMessage());
                showSnackbar("Ошибка загрузки профиля");
            }
        });
    }

    private void updateProfile() {
        String newName = etName.getText().toString().trim();

        if (newName.isEmpty()) {
            etName.setError("Введите имя");
            etName.requestFocus();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            showSnackbar("Пользователь не авторизован");
            return;
        }

        String userId = currentUser.getUid();
        updateUserProfile(userId, newName);
    }

    private void updateUserProfile(String userId, String name) {
        btnSave.setEnabled(false);
        btnSave.setText("Сохранение...");

        DatabaseReference userRef = db.child("users").child(userId);

        // Update basic user info
        userRef.child("name").setValue(name)
                .addOnSuccessListener(aVoid -> {
                    userRef.child("email").setValue(mAuth.getCurrentUser().getEmail())
                            .addOnSuccessListener(aVoid1 -> {
                                btnSave.setEnabled(true);
                                btnSave.setText("Сохранить");
                                showSnackbar("✅ Профиль успешно обновлен");
                                Log.d(TAG, "Profile updated successfully");

                                // Return to previous activity after short delay
                                new android.os.Handler().postDelayed(() -> {
                                    onBackPressed();
                                }, 1000);
                            })
                            .addOnFailureListener(e -> {
                                handleUpdateError(e, "Ошибка обновления email");
                            });
                })
                .addOnFailureListener(e -> {
                    handleUpdateError(e, "Ошибка обновления имени");
                });
    }

    private void handleUpdateError(Exception e, String message) {
        Log.e(TAG, message + ": " + e.getMessage(), e);
        btnSave.setEnabled(true);
        btnSave.setText("Сохранить");
        showSnackbar(message);
    }

    private void showSnackbar(String message) {
        View rootView = findViewById(android.R.id.content);
        if (rootView != null) {
            Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    private void showErrorAndFinish(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: EditProfileActivity destroyed");
    }
}