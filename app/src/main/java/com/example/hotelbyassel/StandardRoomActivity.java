package com.example.hotelbyassel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class StandardRoomActivity extends AppCompatActivity {

    private RecyclerView recyclerRooms;
    private RoomAdapter adapter;
    private final ArrayList<Room> roomList = new ArrayList<>();
    private final Set<String> favoriteIds = new HashSet<>();

    private DatabaseReference roomsRef, favRef;
    private String uid;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.standard_room_activity);

        setTitle("Стандарт бөлмелер");

        initializeViews();
        setupFirebase();
        setupRecyclerView();
        loadFavorites();
        loadRooms();
    }

    private void initializeViews() {
        recyclerRooms = findViewById(R.id.recyclerRooms);
    }

    private void setupFirebase() {
        uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : null;

        roomsRef = FirebaseDatabase.getInstance().getReference("rooms");
        favRef = FirebaseDatabase.getInstance().getReference("users");
    }

    private void setupRecyclerView() {
        recyclerRooms.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RoomAdapter(this, roomList, favoriteIds, new RoomAdapter.OnRoomClickListener() {
            @Override
            public void onRoomClick(Room room) {
                Intent intent = new Intent(StandardRoomActivity.this, RoomDetailsActivity1.class);
                intent.putExtra("roomId", room.getId());
                intent.putExtra("roomName", room.getName());
                intent.putExtra("roomPrice", room.getPrice());
                startActivity(intent);
            }
        });
        recyclerRooms.setAdapter(adapter);
    }

    private void loadFavorites() {
        if (uid != null) {
            favRef.child(uid).child("favorites").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snap) {
                    favoriteIds.clear();
                    for (DataSnapshot child : snap.getChildren()) {
                        String roomId = child.getKey();
                        if (roomId != null) {
                            favoriteIds.add(roomId);
                        }
                    }
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(StandardRoomActivity.this,
                            "Таңдаулыларды жүктеу сәтсіз аяқталды", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loadRooms() {
        roomsRef.orderByChild("type").equalTo("Standard")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        roomList.clear();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            Room r = s.getValue(Room.class);
                            if (r != null && r.isVisible()) {
                                r.setId(s.getKey());
                                roomList.add(r);
                            }
                        }
                        adapter.notifyDataSetChanged();

                        if (roomList.isEmpty()) {
                            Toast.makeText(StandardRoomActivity.this,
                                    "Стандарт бөлмелер табылмады", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(StandardRoomActivity.this,
                                "Бөлмелерді жүктеу сәтсіз: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}