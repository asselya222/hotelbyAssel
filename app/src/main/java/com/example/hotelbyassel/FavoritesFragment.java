package com.example.hotelbyassel;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.HashSet;
import java.util.Set;

public class FavoritesFragment extends Fragment {

    private RecyclerView rv;  // Используется RecyclerView
    private RoomAdapter adapter;
    private final ArrayList<Room> favRooms = new ArrayList<>();
    private final Set<String> favoriteIds = new HashSet<>();

    private DatabaseReference roomsRef, favRef;
    private String uid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_favorites, container, false);
        rv = v.findViewById(R.id.rvFavorites);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RoomAdapter(requireContext(), favRooms, favoriteIds);
        rv.setAdapter(adapter);

        uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        roomsRef = FirebaseDatabase.getInstance().getReference("Rooms");
        favRef = FirebaseDatabase.getInstance().getReference("users");

        if (uid == null) return v;

        // 1) слушаем список ID избранного
        favRef.child(uid).child("favorites").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(DataSnapshot snap) {
                favoriteIds.clear();
                for (DataSnapshot c : snap.getChildren()) favoriteIds.add(c.getKey());
                fetchFavRooms();
            }
            @Override public void onCancelled(DatabaseError error) {}
        });

        return v;
    }

    private void fetchFavRooms() {
        // вытягиваем все комнаты и фильтруем по favoriteIds
        roomsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(DataSnapshot snapshot) {
                favRooms.clear();
                for (DataSnapshot s : snapshot.getChildren()) {
                    if (favoriteIds.contains(s.getKey())) {
                        Room r = s.getValue(Room.class);
                        if (r != null) { r.setId(s.getKey()); }
                        favRooms.add(r);
                    }
                }
                adapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }
}
