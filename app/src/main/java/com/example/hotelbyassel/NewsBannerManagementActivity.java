package com.example.hotelbyassel;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class NewsBannerManagementActivity extends AppCompatActivity {

    private RecyclerView recyclerViewBanners;
    private NewsBannerAdapter bannerAdapter;
    private List<NewsBanner> bannerList;
    private DatabaseReference bannersRef;
    private ProgressBar progressBar;
    private Button btnAddBanner;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_banner_management);

        initViews();
        setupRecyclerView();
        loadBanners();
    }

    private void initViews() {
        recyclerViewBanners = findViewById(R.id.recyclerViewBanners);
        progressBar = findViewById(R.id.progressBar);
        btnAddBanner = findViewById(R.id.btnAddBanner);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        bannerList = new ArrayList<>();
        bannersRef = FirebaseDatabase.getInstance().getReference("news_banners");

        btnAddBanner.setOnClickListener(v -> showAddBannerDialog());
    }

    private void setupRecyclerView() {
        recyclerViewBanners.setLayoutManager(new LinearLayoutManager(this));
        bannerAdapter = new NewsBannerAdapter(bannerList, new NewsBannerAdapter.OnBannerActionListener() {
            @Override
            public void onEditBanner(NewsBanner banner) {
                showEditBannerDialog(banner);
            }

            @Override
            public void onToggleBanner(NewsBanner banner, boolean isActive) {
                updateBannerStatus(banner, isActive);
            }

            @Override
            public void onDeleteBanner(NewsBanner banner) {
                showDeleteConfirmationDialog(banner);
            }
        });
        recyclerViewBanners.setAdapter(bannerAdapter);
    }

    private void loadBanners() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        bannersRef.orderByChild("createdAt").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                bannerList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    NewsBanner banner = snapshot.getValue(NewsBanner.class);
                    if (banner != null) {
                        banner.setId(snapshot.getKey());
                        bannerList.add(banner);
                    }
                }
                bannerAdapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);

                if (bannerList.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(NewsBannerManagementActivity.this,
                        "Баннерлерді жүктеу кезінде қате: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddBannerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Жаңа баннер қосу");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_banner_edit, null);
        builder.setView(dialogView);

        EditText etBannerTitle = dialogView.findViewById(R.id.etBannerTitle);
        EditText etBannerDescription = dialogView.findViewById(R.id.etBannerDescription);
        EditText etBannerImageUrl = dialogView.findViewById(R.id.etBannerImageUrl);
        EditText etBannerNewsText = dialogView.findViewById(R.id.etBannerNewsText);
        Switch switchActive = dialogView.findViewById(R.id.switchActive);

        builder.setPositiveButton("Қосу", (dialog, which) -> {
            String title = etBannerTitle.getText().toString().trim();
            String description = etBannerDescription.getText().toString().trim();
            String imageUrl = etBannerImageUrl.getText().toString().trim();
            String newsText = etBannerNewsText.getText().toString().trim();
            boolean isActive = switchActive.isChecked();

            if (validateBannerInput(title, description, imageUrl)) {
                addNewBanner(title, description, imageUrl, newsText, isActive);
            }
        });

        builder.setNegativeButton("Бас тарту", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showEditBannerDialog(NewsBanner banner) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Баннерді өңдеу");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_banner_edit, null);
        builder.setView(dialogView);

        EditText etBannerTitle = dialogView.findViewById(R.id.etBannerTitle);
        EditText etBannerDescription = dialogView.findViewById(R.id.etBannerDescription);
        EditText etBannerImageUrl = dialogView.findViewById(R.id.etBannerImageUrl);
        EditText etBannerNewsText = dialogView.findViewById(R.id.etBannerNewsText);
        Switch switchActive = dialogView.findViewById(R.id.switchActive);

        // Заполняем текущими данными
        etBannerTitle.setText(banner.getTitle());
        etBannerDescription.setText(banner.getDescription());
        etBannerImageUrl.setText(banner.getImageUrl());
        etBannerNewsText.setText(banner.getNewsText());
        switchActive.setChecked(banner.isActive());

        builder.setPositiveButton("Сақтау", (dialog, which) -> {
            String title = etBannerTitle.getText().toString().trim();
            String description = etBannerDescription.getText().toString().trim();
            String imageUrl = etBannerImageUrl.getText().toString().trim();
            String newsText = etBannerNewsText.getText().toString().trim();
            boolean isActive = switchActive.isChecked();

            if (validateBannerInput(title, description, imageUrl)) {
                updateBanner(banner, title, description, imageUrl, newsText, isActive);
            }
        });

        builder.setNegativeButton("Бас тарту", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private boolean validateBannerInput(String title, String description, String imageUrl) {
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Баннер атауын енгізіңіз", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(description)) {
            Toast.makeText(this, "Баннер сипаттамасын енгізіңіз", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(imageUrl)) {
            Toast.makeText(this, "Сурет URL енгізіңіз", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void addNewBanner(String title, String description, String imageUrl,
                              String newsText, boolean isActive) {
        String bannerId = bannersRef.push().getKey();
        if (bannerId == null) return;

        NewsBanner banner = new NewsBanner(bannerId, title, description, imageUrl,
                newsText, System.currentTimeMillis(), isActive, "");

        bannersRef.child(bannerId).setValue(banner)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Баннер сәтті қосылды", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Қосу кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateBanner(NewsBanner banner, String title, String description,
                              String imageUrl, String newsText, boolean isActive) {
        if (banner.getId() == null) return;

        banner.setTitle(title);
        banner.setDescription(description);
        banner.setImageUrl(imageUrl);
        banner.setNewsText(newsText);
        banner.setActive(isActive);

        bannersRef.child(banner.getId()).setValue(banner)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Баннер сәтті өңделді", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Өңдеу кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateBannerStatus(NewsBanner banner, boolean isActive) {
        if (banner.getId() == null) return;

        bannersRef.child(banner.getId()).child("active").setValue(isActive)
                .addOnSuccessListener(aVoid -> {
                    String message = isActive ? "Баннер белсенді" : "Баннер белсенді емес";
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Күйін өзгерту кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmationDialog(NewsBanner banner) {
        new AlertDialog.Builder(this)
                .setTitle("Баннерді жою")
                .setMessage("'" + banner.getTitle() + "' баннерін жойғыңыз келе ме?")
                .setPositiveButton("Жою", (dialog, which) -> deleteBanner(banner))
                .setNegativeButton("Бас тарту", null)
                .show();
    }

    private void deleteBanner(NewsBanner banner) {
        if (banner.getId() == null) return;

        bannersRef.child(banner.getId()).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Баннер сәтті жойылды", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Жою кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}