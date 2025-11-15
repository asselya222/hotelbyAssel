package com.example.hotelbyassel;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataImporterActivity extends AppCompatActivity {

    private DatabaseReference databaseRef;
    private Button btnImport;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_importer);

        databaseRef = FirebaseDatabase.getInstance().getReference();
        btnImport = findViewById(R.id.btnImport);
        progressBar = findViewById(R.id.progressBar);

        btnImport.setOnClickListener(v -> importDataToFirebase());
    }

    private void importDataToFirebase() {
        btnImport.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        Map<String, Object> data = new HashMap<>();
        Map<String, Object> rooms = new HashMap<>();

        // 10 СТАНДАРТНЫХ НОМЕРОВ
        for (int i = 1; i <= 10; i++) {
            Room room = createStandardRoom(i);
            rooms.put(room.getId(), room);
        }

        // 6 ДЕЛЮКС НОМЕРОВ
        for (int i = 1; i <= 6; i++) {
            Room room = createDeluxeRoom(i);
            rooms.put(room.getId(), room);
        }

        // 5 ЛЮКС НОМЕРОВ
        for (int i = 1; i <= 5; i++) {
            Room room = createLuxuryRoom(i);
            rooms.put(room.getId(), room);
        }

        data.put("rooms", rooms);

        // АДМИНИСТРАТОР
        Map<String, Object> admins = new HashMap<>();
        Admin admin = createAdmin();
        admins.put(admin.getAdminId(), admin);
        data.put("admins", admins);

        // ДЕМО ПОЛЬЗОВАТЕЛЬ
        Map<String, Object> users = new HashMap<>();
        Map<String, Object> demoUser = createDemoUser();
        users.put("demo_user", demoUser);
        data.put("users", users);

        // Запись в Firebase
        databaseRef.updateChildren(data)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    btnImport.setEnabled(true);
                    Toast.makeText(this, "21 комната и админ успешно добавлены!", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnImport.setEnabled(true);
                    Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private Room createStandardRoom(int number) {
        return new Room(
                "standard_" + number,
                "Стандарт номер " + number,
                "standard",
                12000 + (number * 500),
                true,
                "https://images.pexels.com/photos/97083/pexels-photo-97083.jpeg",
                Arrays.asList(
                        "https://images.pexels.com/photos/97083/pexels-photo-97083.jpeg",
                        "https://images.pexels.com/photos/271619/pexels-photo-271619.jpeg"
                ),
                1,
                "30 м²",
                String.valueOf(number),
                "+7-775-743-3081",
                Arrays.asList("WiFi", "TV", "Кондиционер", "Сейф", "Холодильник"),
                2,
                "Стандартный номер с двумя кроватями",
                2, // maxAdults
                2, // maxChildren
                "10" + number, // roomNumber
                3, // roomCount
                new ArrayList<>() // unavailableDates
        );
    }

    private Room createDeluxeRoom(int number) {
        return new Room(
                "deluxe_" + number,
                "Делюкс номер " + number,
                "deluxe",
                20000 + (number * 1000),
                true,
                "https://images.pexels.com/photos/271624/pexels-photo-271624.jpeg",
                Arrays.asList(
                        "https://images.pexels.com/photos/271624/pexels-photo-271624.jpeg",
                        "https://images.pexels.com/photos/258154/pexels-photo-258154.jpeg"
                ),
                1,
                "45 м²",
                String.valueOf(number + 10),
                "+7-775-743-3081",
                Arrays.asList("WiFi", "TV", "Кондиционер", "Сейф", "Мини-бар", "Джакузи", "Балкон"),
                3,
                "Делюкс номер с большой кроватью и диваном",
                3, // maxAdults
                2, // maxChildren
                "20" + number, // roomNumber
                2, // roomCount
                new ArrayList<>() // unavailableDates
        );
    }

    private Room createLuxuryRoom(int number) {
        return new Room(
                "luxury_" + number,
                "Люкс номер " + number,
                "luxury",
                35000 + (number * 2000),
                true,
                "https://images.pexels.com/photos/258154/pexels-photo-258154.jpeg",
                Arrays.asList(
                        "https://images.pexels.com/photos/258154/pexels-photo-258154.jpeg",
                        "https://images.pexels.com/photos/271624/pexels-photo-271624.jpeg",
                        "https://images.pexels.com/photos/164877/pexels-photo-164877.jpeg"
                ),
                2,
                "85 м²",
                String.valueOf(number + 20),
                "+7-775-743-3081",
                Arrays.asList("WiFi", "TV", "Кондиционер", "Сейф", "Мини-бар", "Джакузи", "Сауна", "Балкон", "Кофе машина"),
                4,
                "Люкс номер с гостиной и двумя спальнями",
                4, // maxAdults
                3, // maxChildren
                "30" + number, // roomNumber
                1, // roomCount
                new ArrayList<>() // unavailableDates
        );
    }

    private Admin createAdmin() {
        Admin admin = new Admin();
        admin.setAdminId("admin1");
        admin.setEmail("admin@hotel.com");
        admin.setName("Главный администратор");
        admin.setPermissions(Arrays.asList("view_bookings", "confirm_bookings", "manage_rooms"));
        admin.setSuperAdmin(true);
        return admin;
    }

    private Map<String, Object> createDemoUser() {
        Map<String, Object> demoUser = new HashMap<>();
        demoUser.put("name", "Айгерім");
        demoUser.put("email", "aigerim@example.com");
        demoUser.put("plan", "Basic");

        Map<String, Object> favorites = new HashMap<>();
        favorites.put("standard_1", true);
        favorites.put("deluxe_1", true);
        demoUser.put("favorites", favorites);

        return demoUser;
    }
}