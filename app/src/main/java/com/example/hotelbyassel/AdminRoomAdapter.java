package com.example.hotelbyassel;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdminRoomAdapter extends RecyclerView.Adapter<AdminRoomAdapter.RoomViewHolder> {

    private List<Room> roomList;
    private OnRoomActionListener listener;

    public interface OnRoomActionListener {
        void onEditRoom(Room room);
        void onToggleVisibility(Room room, boolean isVisible);
        void onDeleteRoom(Room room);
    }

    public AdminRoomAdapter(List<Room> roomList, OnRoomActionListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        holder.tvRoomName.setText(room.getName());
        holder.tvRoomDescription.setText(room.getDescription());
        holder.tvRoomPrice.setText("Бағасы: " + (int) room.getPrice() + " тг");
        holder.tvRoomCapacity.setText("Сыйымдылық: " + room.getCapacity() + " адам");

        // Отображаем рейтинг и тип комнаты
        holder.tvRoomRating.setText("Рейтинг: " + room.getRating() + " ★");
        holder.tvRoomType.setText("Түрі: " + room.getType());

        holder.switchVisibility.setChecked(room.isVisible());

        // Переключение видимости
        holder.switchVisibility.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onToggleVisibility(room, isChecked);
            }
        });

        // Редактирование
        holder.btnEditRoom.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditRoom(room);
            }
        });

        // Удаление
        holder.btnDeleteRoom.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteRoom(room);
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList != null ? roomList.size() : 0;
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvRoomDescription, tvRoomPrice, tvRoomCapacity;
        TextView tvRoomRating, tvRoomType; // Новые поля
        Switch switchVisibility;
        Button btnEditRoom, btnDeleteRoom;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvRoomDescription = itemView.findViewById(R.id.tvRoomDescription);
            tvRoomPrice = itemView.findViewById(R.id.tvRoomPrice);
            tvRoomCapacity = itemView.findViewById(R.id.tvRoomCapacity);
            tvRoomRating = itemView.findViewById(R.id.tvRoomRating);
            tvRoomType = itemView.findViewById(R.id.tvRoomType);
            switchVisibility = itemView.findViewById(R.id.switchVisibility);
            btnEditRoom = itemView.findViewById(R.id.btnEditRoom);
            btnDeleteRoom = itemView.findViewById(R.id.btnDeleteRoom);
        }
    }

    public void updateData(List<Room> newRoomList) {
        this.roomList = newRoomList;
        notifyDataSetChanged();
    }
}