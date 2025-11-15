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

public class AdminBookingAdapter extends RecyclerView.Adapter<AdminBookingAdapter.BookingViewHolder> {

    private List<Booking> bookingList;
    private OnBookingActionListener listener;

    public interface OnBookingActionListener {
        void onConfirmBooking(Booking booking);
        void onCancelBooking(Booking booking);
    }

    public AdminBookingAdapter(List<Booking> bookingList, OnBookingActionListener listener) {
        this.bookingList = bookingList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        // Брон ID
        if (booking.getId() != null && booking.getId().length() > 8) {
            holder.tvBookingId.setText("Брон #" + booking.getId().substring(0, 8));
        } else {
            holder.tvBookingId.setText("Брон #" + booking.getId());
        }

        // Бағасы
        holder.tvTotalPrice.setText("Құны: " + (int) booking.getTotalPrice() + " тг");

        // Статус
        String statusText = getStatusText(booking.getStatus());
        holder.tvStatus.setText("Статус: " + statusText);
        holder.tvStatus.setTextColor(getStatusColor(holder.itemView, booking.getStatus()));

        // Брон күні
        if (booking.getBookingDate() != null) {
            holder.tvBookingDate.setText("Брон күні: " + booking.getBookingDate());
        } else {
            holder.tvBookingDate.setText("Брон күні: белгісіз");
        }

        // Бөлме атауы
        if (booking.getRoomName() != null) {
            holder.tvRoomsCount.setText("Бөлме: " + booking.getRoomName());
        } else {
            holder.tvRoomsCount.setText("Бөлме: белгісіз");
        }

        // Күндер
        if (booking.getCheckInDate() != null && booking.getCheckOutDate() != null) {
            holder.tvDates.setText(booking.getCheckInDate() + " - " + booking.getCheckOutDate());
        }

        // Әрекеттер түймелері
        holder.btnConfirm.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConfirmBooking(booking);
            }
        });

        holder.btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCancelBooking(booking);
            }
        });

        // Статус бойынша түймелерді көрсету/жасыру
        boolean isPending = "pending".equals(booking.getStatus());
        holder.btnConfirm.setVisibility(isPending ? View.VISIBLE : View.GONE);
        holder.btnCancel.setVisibility(isPending ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingId, tvTotalPrice, tvStatus, tvBookingDate, tvRoomsCount, tvDates;
        Button btnConfirm, btnCancel;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingId = itemView.findViewById(R.id.tvBookingId);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvBookingDate = itemView.findViewById(R.id.tvBookingDate);
            tvRoomsCount = itemView.findViewById(R.id.tvRoomsCount);
            tvDates = itemView.findViewById(R.id.tvDates);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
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

    private int getStatusColor(View itemView, String status) {
        if (status == null) return ContextCompat.getColor(itemView.getContext(), R.color.gray);

        switch (status) {
            case "pending": return ContextCompat.getColor(itemView.getContext(), R.color.gray);
            case "confirmed": return ContextCompat.getColor(itemView.getContext(), R.color.green);
            case "cancelled": return ContextCompat.getColor(itemView.getContext(), R.color.red);
            case "completed": return ContextCompat.getColor(itemView.getContext(), R.color.black);
            default: return ContextCompat.getColor(itemView.getContext(), R.color.gray);
        }
    }

    public void updateData(List<Booking> newBookingList) {
        this.bookingList = newBookingList;
        notifyDataSetChanged();
    }
}