package com.example.hotelbyassel;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private ViewPager2 heroPager, newsPager;
    private TabLayoutMediator heroMediator, newsMediator;
    private TextView tvNewsTitle, tvNewsDescription;
    private DatabaseReference bannersRef;
    private View rootView; // Добавляем переменную для корневого view

    private final Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    private static final long AUTO_SCROLL_DELAY_MS = 4000;

    private final Runnable autoScrollRunnable = new Runnable() {
        @Override public void run() {
            if (heroPager != null && heroPager.getAdapter() != null) {
                int count = heroPager.getAdapter().getItemCount();
                if (count > 1) {
                    int next = (heroPager.getCurrentItem() + 1) % count;
                    heroPager.setCurrentItem(next, true);
                }
                autoScrollHandler.postDelayed(this, AUTO_SCROLL_DELAY_MS);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_home, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1) Основной баннер (ViewPager2)
        heroPager = view.findViewById(R.id.heroViewPager);

        // 2) Новостной баннер
        newsPager = view.findViewById(R.id.newsViewPager);
        TabLayout newsDots = view.findViewById(R.id.newsDots);
        tvNewsTitle = view.findViewById(R.id.tvNewsTitle);
        tvNewsDescription = view.findViewById(R.id.tvNewsDescription);

        setupHeroBanner();
        setupNewsBanner(newsDots);

        // 3) Клики по карточкам комнат
        ImageView standardImage = view.findViewById(R.id.standard_image);
        ImageView luxImage = view.findViewById(R.id.lux_image);
        ImageView juniorImage = view.findViewById(R.id.junior_image);

        standardImage.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), StandardRoomActivity.class);
            startActivity(intent);
        });

        luxImage.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), DeluxeRoomActivity.class);
            startActivity(intent);
        });

        juniorImage.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LuxuryRoomActivity.class);
            startActivity(intent);
        });
    }

    private void setupHeroBanner() {
        int[] images = {
                R.drawable.ic_home_banner_1,
                R.drawable.ic_home_banner_2,
                R.drawable.ic_home_banner_3,
                R.drawable.ic_home_banner_4,
                R.drawable.ic_home_banner_5
        };
        int[] descs = {
                R.string.ic_home_banner_1,
                R.string.ic_home_banner_2,
                R.string.ic_home_banner_3,
                R.string.ic_home_banner_4,
                R.string.ic_home_banner_5
        };
        CharSequence[] titles = {
                "Қош келдің!",
                "Неге біз?",
                "Бөлмелер",
                "Ескерту!",
                "Контактілер"
        };

        heroPager.setAdapter(new HomeBannerAdapter(requireContext(), images, descs, titles));
        heroPager.setOffscreenPageLimit(1);

        // Исправление: используем rootView или getView() для поиска элементов
        TabLayout dots;
        if (rootView != null) {
            dots = rootView.findViewById(R.id.root);
        } else {
            dots = getView().findViewById(R.id.root);
        }

        if (dots != null) {
            heroMediator = new TabLayoutMediator(dots, heroPager, (tab, position) -> {});
            heroMediator.attach();
        }
    }

    private void setupNewsBanner(TabLayout newsDots) {
        bannersRef = FirebaseDatabase.getInstance().getReference("news_banners");

        bannersRef.orderByChild("active").equalTo(true)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<NewsBanner> activeBanners = new ArrayList<>();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            NewsBanner banner = s.getValue(NewsBanner.class);
                            if (banner != null && banner.isActive()) {
                                banner.setId(s.getKey());
                                activeBanners.add(banner);
                            }
                        }

                        if (!activeBanners.isEmpty()) {
                            // Показываем баннеры
                            NewsBannerAdapter adapter = new NewsBannerAdapter(activeBanners);
                            newsPager.setAdapter(adapter);

                            // Настраиваем индикаторы
                            if (newsMediator != null) {
                                newsMediator.detach();
                            }
                            newsMediator = new TabLayoutMediator(newsDots, newsPager, (tab, position) -> {});
                            newsMediator.attach();

                            // Обновляем текст при перелистывании
                            newsPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                                @Override
                                public void onPageSelected(int position) {
                                    if (position < activeBanners.size()) {
                                        NewsBanner currentBanner = activeBanners.get(position);
                                        tvNewsTitle.setText(currentBanner.getTitle());
                                        tvNewsDescription.setText(currentBanner.getDescription());

                                        // Показываем текстовые элементы
                                        tvNewsTitle.setVisibility(View.VISIBLE);
                                        tvNewsDescription.setVisibility(View.VISIBLE);
                                    }
                                }
                            });

                            // Устанавливаем первый баннер
                            if (!activeBanners.isEmpty()) {
                                NewsBanner firstBanner = activeBanners.get(0);
                                tvNewsTitle.setText(firstBanner.getTitle());
                                tvNewsDescription.setText(firstBanner.getDescription());
                                tvNewsTitle.setVisibility(View.VISIBLE);
                                tvNewsDescription.setVisibility(View.VISIBLE);
                            }

                            // Показываем все элементы новостного баннера
                            newsPager.setVisibility(View.VISIBLE);
                            newsDots.setVisibility(View.VISIBLE);
                        } else {
                            // Скрываем если нет активных баннеров
                            newsPager.setVisibility(View.GONE);
                            newsDots.setVisibility(View.GONE);
                            tvNewsTitle.setVisibility(View.GONE);
                            tvNewsDescription.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Скрываем при ошибке
                        newsPager.setVisibility(View.GONE);
                        newsDots.setVisibility(View.GONE);
                        tvNewsTitle.setVisibility(View.GONE);
                        tvNewsDescription.setVisibility(View.GONE);
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        autoScrollHandler.postDelayed(autoScrollRunnable, AUTO_SCROLL_DELAY_MS);
    }

    @Override
    public void onPause() {
        super.onPause();
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (heroMediator != null) {
            heroMediator.detach();
        }
        if (newsMediator != null) {
            newsMediator.detach();
        }
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
        heroPager = null;
        newsPager = null;
        rootView = null; // Очищаем ссылку
    }
}