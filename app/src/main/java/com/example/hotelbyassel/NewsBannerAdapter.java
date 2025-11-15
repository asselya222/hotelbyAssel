package com.example.hotelbyassel;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class NewsBannerAdapter extends RecyclerView.Adapter<NewsBannerAdapter.BannerViewHolder> {

    private List<NewsBanner> bannerList;
    private OnBannerActionListener listener;

    public interface OnBannerActionListener {
        void onEditBanner(NewsBanner banner);
        void onToggleBanner(NewsBanner banner, boolean isActive);
        void onDeleteBanner(NewsBanner banner);
    }

    public NewsBannerAdapter(List<NewsBanner> bannerList, OnBannerActionListener listener) {
        this.bannerList = bannerList;
        this.listener = listener;
    }

    // Конструктор для HomeFragment (без listener)
    public NewsBannerAdapter(List<NewsBanner> bannerList) {
        this.bannerList = bannerList;
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_banner_slide, parent, false);
        return new BannerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        NewsBanner banner = bannerList.get(position);
        holder.bind(banner);
    }

    @Override
    public int getItemCount() {
        return bannerList.size();
    }

    class BannerViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBanner;

        BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBanner = itemView.findViewById(R.id.imgBanner);
        }

        void bind(NewsBanner banner) {
            // Загружаем изображение баннера
            Glide.with(itemView.getContext())
                    .load(banner.getImageUrl())
                    .placeholder(R.drawable.ic_add)
                    .error(R.drawable.ic_error_image)
                    .into(imgBanner);
        }
    }
}