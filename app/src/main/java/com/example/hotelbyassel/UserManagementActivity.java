package com.example.hotelbyassel;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class UserManagementActivity extends AppCompatActivity {

    private RecyclerView recyclerViewUsers;
    private UserAdapter userAdapter;
    private List<User> userList;
    private DatabaseReference usersRef, blacklistRef;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        initViews();
        setupRecyclerView();
        loadUsers();
    }

    private void initViews() {
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        userList = new ArrayList<>();
        usersRef = FirebaseDatabase.getInstance().getReference("users");
        blacklistRef = FirebaseDatabase.getInstance().getReference("blacklist");
    }

    private void setupRecyclerView() {
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(userList, new UserAdapter.OnUserActionListener() {
            @Override
            public void onDeleteUser(User user) {
                deleteUser(user);
            }

            @Override
            public void onToggleBlacklist(User user, boolean addToBlacklist) {
                if (addToBlacklist) {
                    addToBlacklist(user);
                } else {
                    removeFromBlacklist(user);
                }
            }
        });
        recyclerViewUsers.setAdapter(userAdapter);
    }

    private void loadUsers() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                userList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        user.setId(snapshot.getKey()); // Устанавливаем ID из Firebase
                        userList.add(user);
                    }
                }
                userAdapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);

                // Показываем сообщение если список пуст
                if (userList.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(UserManagementActivity.this,
                        "Пайдаланушыларды жүктеу кезінде қате: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteUser(User user) {
        if (user.getId() == null) return;

        usersRef.child(user.getId()).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Пайдаланушы жойылды", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Жою кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void addToBlacklist(User user) {
        if (user.getId() == null) return;

        // Обновляем статус в основном списке пользователей
        usersRef.child(user.getId()).child("blacklisted").setValue(true)
                .addOnSuccessListener(aVoid -> {
                    // Также добавляем в отдельную коллекцию черного списка
                    blacklistRef.child(user.getId()).setValue(user)
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(this, "Пайдаланушы қара тізімге қосылды", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Қара тізімге қосу кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Статусты өзгерту кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void removeFromBlacklist(User user) {
        if (user.getId() == null) return;

        // Обновляем статус в основном списке пользователей
        usersRef.child(user.getId()).child("blacklisted").setValue(false)
                .addOnSuccessListener(aVoid -> {
                    // Удаляем из коллекции черного списка
                    blacklistRef.child(user.getId()).removeValue()
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(this, "Пайдаланушы қара тізімнен алынып тасталды", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Өшіру кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Статусты өзгерту кезінде қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}