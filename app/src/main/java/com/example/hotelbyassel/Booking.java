package com.example.hotelbyassel;

import java.util.List;

public class Booking {
    private String id;
    private String userId;
    private String roomId;
    private String roomName;
    private String checkInDate;
    private String checkOutDate;
    private int nights;
    private int adults;
    private int children;
    private double basePrice;
    private double additionalServicesPrice;
    private double totalPrice;
    private List<String> additionalServices;
    private String status; // "pending", "confirmed", "cancelled", "completed"
    private String paymentMethod;
    private String bookingDate;
    private String contactPhone;
    private String specialRequests;

    // Конструктор по умолчанию для Firebase
    public Booking() {}

    public Booking(String id, String userId, String roomId, String roomName, String checkInDate,
                   String checkOutDate, int nights, int adults, int children, double basePrice,
                   double additionalServicesPrice, double totalPrice, List<String> additionalServices,
                   String status, String paymentMethod, String bookingDate, String contactPhone,
                   String specialRequests) {
        this.id = id;
        this.userId = userId;
        this.roomId = roomId;
        this.roomName = roomName;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.nights = nights;
        this.adults = adults;
        this.children = children;
        this.basePrice = basePrice;
        this.additionalServicesPrice = additionalServicesPrice;
        this.totalPrice = totalPrice;
        this.additionalServices = additionalServices;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.bookingDate = bookingDate;
        this.contactPhone = contactPhone;
        this.specialRequests = specialRequests;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getCheckInDate() { return checkInDate; }
    public void setCheckInDate(String checkInDate) { this.checkInDate = checkInDate; }

    public String getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(String checkOutDate) { this.checkOutDate = checkOutDate; }

    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }

    public int getAdults() { return adults; }
    public void setAdults(int adults) { this.adults = adults; }

    public int getChildren() { return children; }
    public void setChildren(int children) { this.children = children; }

    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }

    public double getAdditionalServicesPrice() { return additionalServicesPrice; }
    public void setAdditionalServicesPrice(double additionalServicesPrice) { this.additionalServicesPrice = additionalServicesPrice; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public List<String> getAdditionalServices() { return additionalServices; }
    public void setAdditionalServices(List<String> additionalServices) { this.additionalServices = additionalServices; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }
}