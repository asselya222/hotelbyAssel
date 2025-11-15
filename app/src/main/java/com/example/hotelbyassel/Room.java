package com.example.hotelbyassel;

import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;

public class Room implements Serializable {
    private String id;
    private String name;
    private String type;
    private double price;
    private boolean available;
    private String imageUrl;
    private List<String> images;
    private int bedrooms;
    private String size;
    private String floor;
    private String contactInfo;
    private List<String> amenities;
    private int maxGuests;
    private String description;
    private int maxAdults;
    private int maxChildren;
    private String roomNumber;
    private int roomCount;
    private List<String> unavailableDates;
    private boolean visible;
    private int capacity;
    private String roomId;

    // Новые поля для рейтинга и баннеров
    private double rating;
    private int reviewCount;
    private String adminNotes;
    private boolean isFeatured;
    private String bannerImageUrl;

    public Room() {
        this.amenities = new ArrayList<>();
        this.images = new ArrayList<>();
        this.unavailableDates = new ArrayList<>();
        this.rating = 0.0;
        this.reviewCount = 0;
        this.isFeatured = false;
        this.visible = true;
        this.available = true;
    }

    public Room(String roomId, String name, String description, double price, boolean visible) {
        this();
        this.roomId = roomId;
        this.id = roomId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.visible = visible;
        this.available = true;
        this.capacity = 2;
        this.type = "Standard";
        this.maxGuests = 2;
    }

    public Room(String id, String name, String type, double price, boolean available,
                String imageUrl, List<String> images, int bedrooms, String size, String floor,
                String contactInfo, List<String> amenities, int maxGuests, String description,
                int maxAdults, int maxChildren, String roomNumber, int roomCount,
                List<String> unavailableDates) {
        this();
        this.id = id;
        this.name = name;
        this.type = type;
        this.price = price;
        this.available = available;
        this.imageUrl = imageUrl;
        this.images = images != null ? images : new ArrayList<>();
        this.bedrooms = bedrooms;
        this.size = size;
        this.floor = floor;
        this.contactInfo = contactInfo;
        this.amenities = amenities != null ? amenities : new ArrayList<>();
        this.maxGuests = maxGuests;
        this.description = description;
        this.maxAdults = maxAdults;
        this.maxChildren = maxChildren;
        this.roomNumber = roomNumber;
        this.roomCount = roomCount;
        this.unavailableDates = unavailableDates != null ? unavailableDates : new ArrayList<>();
        this.visible = true;
        this.capacity = maxGuests;
        this.roomId = id;
    }

    // Геттеры и сеттеры для всех полей
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images != null ? images : new ArrayList<>(); }

    public int getBedrooms() { return bedrooms; }
    public void setBedrooms(int bedrooms) { this.bedrooms = bedrooms; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public List<String> getAmenities() { return amenities; }
    public void setAmenities(List<String> amenities) { this.amenities = amenities != null ? amenities : new ArrayList<>(); }

    public void setAmenitiesFromString(String amenitiesString) {
        if (amenitiesString != null && !amenitiesString.isEmpty()) {
            String[] amenitiesArray = amenitiesString.split(",");
            this.amenities = new ArrayList<>();
            for (String amenity : amenitiesArray) {
                this.amenities.add(amenity.trim());
            }
        } else {
            this.amenities = new ArrayList<>();
        }
    }

    public String getAmenitiesAsString() {
        if (amenities == null || amenities.isEmpty()) {
            return "";
        }
        return String.join(", ", amenities);
    }

    public int getMaxGuests() { return maxGuests; }
    public void setMaxGuests(int maxGuests) { this.maxGuests = maxGuests; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getMaxAdults() { return maxAdults; }
    public void setMaxAdults(int maxAdults) { this.maxAdults = maxAdults; }

    public int getMaxChildren() { return maxChildren; }
    public void setMaxChildren(int maxChildren) { this.maxChildren = maxChildren; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public int getRoomCount() { return roomCount; }
    public void setRoomCount(int roomCount) { this.roomCount = roomCount; }

    public List<String> getUnavailableDates() { return unavailableDates; }
    public void setUnavailableDates(List<String> unavailableDates) { this.unavailableDates = unavailableDates != null ? unavailableDates : new ArrayList<>(); }

    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) {
        this.roomId = roomId;
        this.id = roomId;
    }

    // Новые геттеры и сеттеры
    public double getRating() { return rating; }
    public void setRating(double rating) {
        this.rating = Math.max(0, Math.min(5, rating)); // Ограничение 0-5
    }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }

    public boolean isFeatured() { return isFeatured; }
    public void setFeatured(boolean featured) { isFeatured = featured; }

    public String getBannerImageUrl() { return bannerImageUrl; }
    public void setBannerImageUrl(String bannerImageUrl) { this.bannerImageUrl = bannerImageUrl; }

    // Вспомогательные методы
    public String getFormattedPrice() {
        return String.format("%,.0f тг", price);
    }

    public String getRatingStars() {
        return "★ " + String.format("%.1f", rating);
    }

    public boolean hasImages() {
        return images != null && !images.isEmpty();
    }

    public String getMainImage() {
        if (hasImages()) {
            return images.get(0);
        }
        return imageUrl;
    }

    public void addAmenity(String amenity) {
        if (amenities == null) {
            amenities = new ArrayList<>();
        }
        if (!amenities.contains(amenity)) {
            amenities.add(amenity);
        }
    }

    public void removeAmenity(String amenity) {
        if (amenities != null) {
            amenities.remove(amenity);
        }
    }
}