package com.example.hotelbyassel;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotelbyassel.R;

public class HomeBannerAdapter extends RecyclerView.Adapter<HomeBannerAdapter.BannerVH> {

    private final Context context;
    @DrawableRes
    private final int[] imageRes;          // drawable ресурсы баннеров
    @StringRes
    private final int[] descStringRes;     // строки для contentDescription
    private final CharSequence[] overlayTexts; // текст на баннере (можно пустым)

    public HomeBannerAdapter(Context context,
                         @DrawableRes int[] imageRes,
                         @StringRes int[] descStringRes,
                         CharSequence[] overlayTexts) {
        this.context = context;
        this.imageRes = imageRes;
        this.descStringRes = descStringRes;
        this.overlayTexts = overlayTexts;
    }

    @NonNull
    @Override
    public BannerVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_banner, parent, false);
        return new BannerVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerVH holder, int position) {
        holder.image.setImageResource(imageRes[position]);
        holder.image.setContentDescription(context.getString(descStringRes[position]));

        // Текст можно отключить, если пустой
        CharSequence t = overlayTexts[position];
        if (t == null || t.length() == 0) {
            holder.text.setVisibility(View.GONE);
        } else {
            holder.text.setVisibility(View.VISIBLE);
            holder.text.setText(t);
        }
    }

    @Override
    public int getItemCount() {
        return imageRes.length;
    }

    static class BannerVH extends RecyclerView.ViewHolder {
        ImageView image;
        TextView text;

        BannerVH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.bannerImage);
            text  = itemView.findViewById(R.id.bannerText);
        }
    }
}
