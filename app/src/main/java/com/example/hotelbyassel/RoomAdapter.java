package com.example.hotelbyassel;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Set;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Room> roomList;
    private final Set<String> favoriteIds;
    private OnRoomClickListener listener;

    private final DatabaseReference favRef;
    private final String uid;

    // Интерфейс для обработки кликов по комнате
    public interface OnRoomClickListener {
        void onRoomClick(Room room);
    }

    // Конструктор с listener
    public RoomAdapter(Context context, ArrayList<Room> roomList, Set<String> favoriteIds, OnRoomClickListener listener) {
        this.context = context;
        this.roomList = roomList;
        this.favoriteIds = favoriteIds;
        this.listener = listener;

        uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : null;

        favRef = FirebaseDatabase.getInstance().getReference("users");
    }

    // Старый конструктор для обратной совместимости
    public RoomAdapter(Context context, ArrayList<Room> roomList, Set<String> favoriteIds) {
        this(context, roomList, favoriteIds, null);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_room, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Room room = roomList.get(position);
        if (room != null) {
            holder.bind(room, favoriteIds.contains(room.getId()));
        }
    }

    @Override
    public int getItemCount() {
        return roomList != null ? roomList.size() : 0;
    }

    // Метод для обновления данных
    public void updateData(ArrayList<Room> newRoomList, Set<String> newFavoriteIds) {
        this.roomList.clear();
        this.roomList.addAll(newRoomList);
        this.favoriteIds.clear();
        this.favoriteIds.addAll(newFavoriteIds);
        notifyDataSetChanged();
    }

    // Метод для установки listener
    public void setOnRoomClickListener(OnRoomClickListener listener) {
        this.listener = listener;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgRoom;
        TextView tvRoomName, tvRoomType, tvRoomPrice, tvAvailability, tvRoomRating; // Добавлен tvRoomRating
        FloatingActionButton btnLike;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgRoom = itemView.findViewById(R.id.imgRoom);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvRoomType = itemView.findViewById(R.id.tvRoomType);
            tvRoomPrice = itemView.findViewById(R.id.tvRoomPrice);
            tvAvailability = itemView.findViewById(R.id.tvAvailability);
            tvRoomRating = itemView.findViewById(R.id.tvRoomRating); // Инициализация рейтинга
            btnLike = itemView.findViewById(R.id.btnLike);

            // FAB карта фокусын алып қалмау үшін
            btnLike.setFocusable(false);
            btnLike.setClickable(true);
        }

        void bind(Room room, boolean isFav) {
            if (room == null) return;

            // Устанавливаем данные комнаты
            tvRoomName.setText(room.getName() != null ? room.getName() : "Аты жоқ бөлме");
            tvRoomType.setText(room.getType() != null ? room.getType() : "Түрі белгісіз");
            tvRoomPrice.setText("$" + (int) room.getPrice());

            // Отображаем рейтинг
            if (room.getRating() > 0) {
                String ratingText = String.format("★ %.1f", room.getRating());
                if (room.getReviewCount() > 0) {
                    ratingText += String.format(" (%d)", room.getReviewCount());
                }
                tvRoomRating.setText(ratingText);
                tvRoomRating.setVisibility(View.VISIBLE);
            } else {
                tvRoomRating.setVisibility(View.GONE);
            }

            boolean isAvailable = room.isAvailable();
            tvAvailability.setText(isAvailable ? "Бос" : "Брондалған");
            tvAvailability.setTextColor(ContextCompat.getColor(
                    itemView.getContext(),
                    isAvailable ? R.color.green : R.color.red
            ));

            // Загрузка изображения с улучшенной обработкой
            if (room.getImageUrl() != null && !room.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(room.getImageUrl())
                        .placeholder(R.drawable.ic_room_placeholder)
                        .error(R.drawable.ic_error_image)
                        .transition(DrawableTransitionOptions.withCrossFade())
                        .centerCrop()
                        .into(imgRoom);
            } else {
                imgRoom.setImageResource(R.drawable.ic_room_placeholder);
            }

            applyHeart(isFav);

            // Картаға басу - мәліметтерді ашу
            itemView.setOnClickListener(v -> {
                if (room.getId() == null) {
                    Toast.makeText(context, "Бөлме ақпараты жүктелуде", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Используем listener если он установлен, иначе старый код
                if (listener != null) {
                    listener.onRoomClick(room);
                } else {
                    // Старая логика для обратной совместимости
                    try {
                        Context c = v.getContext();
                        Intent i = new Intent(c, RoomDetailsActivity1.class);
                        i.putExtra("roomId", room.getId());
                        i.putExtra("roomName", room.getName());
                        i.putExtra("roomPrice", room.getPrice());
                        c.startActivity(i);
                    } catch (Exception e) {
                        Toast.makeText(context, "Бөлмені ашу мүмкін емес", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // Жүрекшеге басу - таңдаулыларға қосу/жою
            btnLike.setOnClickListener(v -> {
                if (uid == null) {
                    Toast.makeText(context, "Бұл функцияға қол жеткізу үшін жүйеге кіріңіз", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (room.getId() == null) {
                    Toast.makeText(context, "Бөлме ақпараты жүктелуде", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Временно disable кнопку чтобы избежать множественных нажатий
                btnLike.setEnabled(false);

                boolean newState = !favoriteIds.contains(room.getId());
                DatabaseReference userFavRef = favRef.child(uid).child("favorites").child(room.getId());

                try {
                    if (newState) {
                        userFavRef.setValue(true)
                                .addOnSuccessListener(aVoid -> {
                                    favoriteIds.add(room.getId());
                                    applyHeart(true);
                                    Toast.makeText(context, "Таңдаулыларға қосылды", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(context, "Қосу сәтсіз аяқталды", Toast.LENGTH_SHORT).show();
                                    applyHeart(false);
                                })
                                .addOnCompleteListener(task -> {
                                    btnLike.setEnabled(true);
                                });
                    } else {
                        userFavRef.removeValue()
                                .addOnSuccessListener(aVoid -> {
                                    favoriteIds.remove(room.getId());
                                    applyHeart(false);
                                    Toast.makeText(context, "Таңдаулылардан жойылды", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(context, "Жою сәтсіз аяқталды", Toast.LENGTH_SHORT).show();
                                    applyHeart(true);
                                })
                                .addOnCompleteListener(task -> {
                                    btnLike.setEnabled(true);
                                });
                    }
                } catch (Exception e) {
                    btnLike.setEnabled(true);
                    Toast.makeText(context, "Операция сәтсіз аяқталды", Toast.LENGTH_SHORT).show();
                }

                // Вибрация
                try {
                    v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
                } catch (Exception e) {
                    // Игнорируем ошибки вибрации
                }
            });
        }

        void applyHeart(boolean isFav) {
            try {
                btnLike.setImageResource(isFav ?
                        R.drawable.ic_favorite_24 : R.drawable.ic_favorite_border_24);
                int tint = ContextCompat.getColor(itemView.getContext(),
                        isFav ? R.color.heart_red : R.color.gold);
                btnLike.setImageTintList(ColorStateList.valueOf(tint));
                btnLike.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(itemView.getContext(), R.color.white)));
            } catch (Exception e) {
                // Игнорируем ошибки применения стилей
            }
        }
    }
}