package com.example.hotelbyassel;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onDeleteUser(User user);
        void onToggleBlacklist(User user, boolean addToBlacklist);
    }

    public UserAdapter(List<User> userList, OnUserActionListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        holder.tvUserName.setText(user.getName() != null ? user.getName() : "Аты жоқ");
        holder.tvUserEmail.setText(user.getEmail() != null ? user.getEmail() : "Email жоқ");
        holder.tvUserPlan.setText("План: " + (user.getPlan() != null ? user.getPlan() : "Жоқ"));

        // Обновляем кнопку черного списка в зависимости от статуса
        updateBlacklistButton(holder, user.isBlacklisted());

        // Кнопка удаления
        holder.btnDeleteUser.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteUser(user);
            }
        });

        // Кнопка черного списка
        holder.btnBlacklist.setOnClickListener(v -> {
            if (listener != null) {
                boolean newBlacklistStatus = !user.isBlacklisted();
                listener.onToggleBlacklist(user, newBlacklistStatus);
                // Временно обновляем UI (окончательно обновится после изменения в базе)
                updateBlacklistButton(holder, newBlacklistStatus);
            }
        });
    }

    private void updateBlacklistButton(UserViewHolder holder, boolean isBlacklisted) {
        if (isBlacklisted) {
            holder.btnBlacklist.setText("Тізімнен алу");
            holder.btnBlacklist.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(holder.itemView.getContext(), R.color.green)
                    )
            );
        } else {
            holder.btnBlacklist.setText("Қара тізім");
            holder.btnBlacklist.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(holder.itemView.getContext(), R.color.black)
                    )
            );
        }
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserEmail, tvUserPlan;
        Button btnDeleteUser, btnBlacklist;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserPlan = itemView.findViewById(R.id.tvUserPlan);
            btnDeleteUser = itemView.findViewById(R.id.btnDeleteUser);
            btnBlacklist = itemView.findViewById(R.id.btnBlacklist);
        }
    }

    public void updateData(List<User> newUserList) {
        this.userList = newUserList;
        notifyDataSetChanged();
    }
}