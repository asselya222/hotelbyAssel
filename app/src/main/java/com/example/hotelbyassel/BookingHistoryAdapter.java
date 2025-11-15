package com.example.hotelbyassel;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookingHistoryAdapter extends RecyclerView.Adapter<BookingHistoryAdapter.ViewHolder> {

    private List<Booking> bookingList;

    public BookingHistoryAdapter(List<Booking> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        holder.tvRoomName.setText(booking.getRoomName());
        holder.tvCheckIn.setText(booking.getCheckInDate());
        holder.tvCheckOut.setText(booking.getCheckOutDate());
        holder.tvPaymentMethod.setText(booking.getPaymentMethod());
        holder.tvTotalPrice.setText(String.format("$%.2f", booking.getTotalPrice()));

        // Обновленный статус с переводом
        String statusText = getStatusText(booking.getStatus());
        holder.tvStatus.setText(statusText);

        // Устанавливаем цвет статуса
        int statusColor = R.color.black;
        if ("confirmed".equals(booking.getStatus())) {
            statusColor = R.color.green;
        } else if ("cancelled".equals(booking.getStatus())) {
            statusColor = R.color.red;
        } else if ("completed".equals(booking.getStatus())) {
            statusColor = R.color.primary_blue;
        }
        holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), statusColor));
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    private String getStatusText(String status) {
        if (status == null) return "Белгісіз";

        switch (status) {
            case "pending": return "Күтілуде";
            case "confirmed": return "Расталды";
            case "cancelled": return "Бас тартылды";
            case "completed": return "Аяқталды";
            default: return status;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvCheckIn, tvCheckOut, tvPaymentMethod, tvTotalPrice, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvCheckIn = itemView.findViewById(R.id.tvCheckIn);
            tvCheckOut = itemView.findViewById(R.id.tvCheckOut);
            tvPaymentMethod = itemView.findViewById(R.id.tvPaymentMethod);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}