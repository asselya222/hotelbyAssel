package com.example.hotelbyassel;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";

    private TextView tvName, tvEmail;
    private CircleImageView ivAvatar;
    private MaterialCardView cardAdmin, cardContacts, cardFavorites, cardHistory, cardEditProfile, cardLogout;

    private FirebaseAuth mAuth;
    private DatabaseReference db;

    public ProfileFragment() { }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: Creating profile fragment view");
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated: Initializing profile fragment");

        try {
            // Firebase initialization
            mAuth = FirebaseAuth.getInstance();
            db = FirebaseDatabase.getInstance().getReference();

            // View initialization
            initViews(view);
            setupClickListeners();
            loadUserProfile();

        } catch (Exception e) {
            Log.e(TAG, "Error in onViewCreated: " + e.getMessage(), e);
            showToast("Ошибка инициализации профиля");
        }
    }

    private void initViews(View view) {
        try {
            tvName = view.findViewById(R.id.tvName);
            tvEmail = view.findViewById(R.id.tvEmail);
            ivAvatar = view.findViewById(R.id.ivAvatar);

            // Cards initialization
            cardAdmin = view.findViewById(R.id.cardAdmin);
            cardContacts = view.findViewById(R.id.cardContacts);
            cardFavorites = view.findViewById(R.id.cardFavorites);
            cardHistory = view.findViewById(R.id.cardHistory);
            cardEditProfile = view.findViewById(R.id.cardEditProfile);
            cardLogout = view.findViewById(R.id.cardLogout);

            // Validate views
            if (cardEditProfile == null) {
                Log.e(TAG, "cardEditProfile is null!");
            } else {
                Log.d(TAG, "All views initialized successfully");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
        }
    }

    private void setupClickListeners() {
        // Edit Profile
        cardEditProfile.setOnClickListener(v -> {
            Log.d(TAG, "Edit profile clicked");
            try {
                Intent intent = new Intent(requireActivity(), EditProfileActivity.class);
                startActivity(intent);
                Log.d(TAG, "EditProfileActivity started successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error starting EditProfileActivity: " + e.getMessage(), e);
                showToast("Ошибка открытия редактирования профиля");
            }
        });

        // Contacts
        cardContacts.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(requireActivity(), ContactsActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Log.e(TAG, "Error starting ContactsActivity: " + e.getMessage(), e);
                showToast("Ошибка открытия контактов");
            }
        });

        // Favorites
        cardFavorites.setOnClickListener(v -> {
            try {
                FavoritesFragment favoritesFragment = new FavoritesFragment();
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, favoritesFragment)
                        .addToBackStack("favorites")
                        .commit();
            } catch (Exception e) {
                Log.e(TAG, "Error opening favorites: " + e.getMessage(), e);
                showToast("Ошибка открытия избранного");
            }
        });

        // Booking History
        cardHistory.setOnClickListener(v -> {
            try {
                BookingHistoryFragment bookingHistoryFragment = new BookingHistoryFragment();
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, bookingHistoryFragment)
                        .addToBackStack("history")
                        .commit();
            } catch (Exception e) {
                Log.e(TAG, "Error opening booking history: " + e.getMessage(), e);
                showToast("Ошибка открытия истории бронирований");
            }
        });

        // Admin Panel
        cardAdmin.setOnClickListener(v -> startAdminOTPAuthentication());

        // Logout
        cardLogout.setOnClickListener(v -> logoutUser());
    }

    private void startAdminOTPAuthentication() {
        try {
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
            builder.setTitle("🔐 Административный доступ");
            builder.setMessage("Для входа в административную панель введите email администратора:");

            final android.widget.EditText input = new android.widget.EditText(requireContext());
            input.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            input.setHint("admin@hotel.com");
            input.setPadding(50, 30, 50, 30);
            builder.setView(input);

            builder.setPositiveButton("Продолжить", (dialog, which) -> {
                String email = input.getText().toString().trim();
                if (email.isEmpty()) {
                    showToast("Введите email");
                    return;
                }
                checkAdminAndSendOTP(email);
            });

            builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
            builder.show();

        } catch (Exception e) {
            Log.e(TAG, "Error in admin authentication: " + e.getMessage(), e);
            showToast("Ошибка административной аутентификации");
        }
    }

    private void checkAdminAndSendOTP(String email) {
        db.child("admins").orderByChild("email").equalTo(email)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (!isAdded()) return;

                        if (dataSnapshot.exists()) {
                            try {
                                Intent intent = new Intent(requireActivity(), AdminLoginActivity.class);
                                intent.putExtra("admin_email", email);
                                startActivity(intent);
                            } catch (Exception e) {
                                Log.e(TAG, "Error starting AdminLoginActivity: " + e.getMessage(), e);
                                showToast("Ошибка открытия админ панели");
                            }
                        } else {
                            showToast("❌ Администратор с таким email не найден");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        if (!isAdded()) return;
                        Log.e(TAG, "Database error in checkAdmin: " + databaseError.getMessage());
                        showToast("Ошибка базы данных: " + databaseError.getMessage());
                    }
                });
    }

    private void loadUserProfile() {
        FirebaseUser current = mAuth.getCurrentUser();
        if (current == null) {
            if (isAdded()) {
                showToast("Пользователь не авторизован");
            }
            return;
        }

        String userId = current.getUid();
        db.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!isAdded()) return;

                try {
                    if (dataSnapshot.exists()) {
                        // Get user data
                        String name = dataSnapshot.child("name").getValue(String.class);
                        String email = dataSnapshot.child("email").getValue(String.class);
                        String avatarUrl = dataSnapshot.child("avatarUrl").getValue(String.class);

                        // Set data
                        tvName.setText(name != null ? name : "Пользователь");
                        tvEmail.setText(email != null ? email : current.getEmail());

                        // Load avatar
                        if (avatarUrl != null && !avatarUrl.isEmpty()) {
                            Glide.with(requireContext())
                                    .load(avatarUrl)
                                    .placeholder(R.drawable.ic_profile_placeholder)
                                    .error(R.drawable.ic_profile_placeholder)
                                    .into(ivAvatar);
                        } else {
                            ivAvatar.setImageResource(R.drawable.ic_profile_placeholder);
                        }

                    } else {
                        // If no data in database, use Firebase Auth data
                        tvName.setText("Пользователь");
                        tvEmail.setText(current.getEmail());
                        ivAvatar.setImageResource(R.drawable.ic_profile_placeholder);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error processing user data: " + e.getMessage(), e);
                    setDefaultUserData(current);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (!isAdded()) return;
                Log.e(TAG, "Database error in loadUserProfile: " + error.getMessage());
                setDefaultUserData(current);
            }
        });
    }

    private void setDefaultUserData(FirebaseUser current) {
        try {
            tvName.setText("Пользователь");
            tvEmail.setText(current.getEmail());
            ivAvatar.setImageResource(R.drawable.ic_profile_placeholder);
        } catch (Exception e) {
            Log.e(TAG, "Error setting default user data: " + e.getMessage(), e);
        }
    }

    private void logoutUser() {
        try {
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
            builder.setTitle("🚪 Выход");
            builder.setMessage("Вы уверены, что хотите выйти из аккаунта?");

            builder.setPositiveButton("Выйти", (dialog, which) -> {
                try {
                    mAuth.signOut();
                    showToast("Вы вышли из аккаунта");

                    Intent intent = new Intent(requireActivity(), IntroActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                } catch (Exception e) {
                    Log.e(TAG, "Error during logout: " + e.getMessage(), e);
                    showToast("Ошибка при выходе из аккаунта");
                }
            });

            builder.setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss());
            builder.show();

        } catch (Exception e) {
            Log.e(TAG, "Error showing logout dialog: " + e.getMessage(), e);
            showToast("Ошибка при выходе из аккаунта");
        }
    }

    private void showToast(String message) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView: Profile fragment destroyed");
    }
}