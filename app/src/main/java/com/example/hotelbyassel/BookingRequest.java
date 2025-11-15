package com.example.hotelbyassel;

import java.util.Date;

public class BookingRequest {
    private Room room;
    private Date checkInDate;
    private Date checkOutDate;
    private int adultsCount;
    private int childrenCount;
    private int nights;

    // Конструктор по умолчанию (обязателен для Firebase)
    public BookingRequest() {
    }

    public BookingRequest(Room room, Date checkInDate, Date checkOutDate, int adultsCount, int childrenCount, int nights) {
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.adultsCount = adultsCount;
        this.childrenCount = childrenCount;
        this.nights = nights;
    }

    // Геттеры и сеттеры
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public Date getCheckInDate() { return checkInDate; }
    public void setCheckInDate(Date checkInDate) { this.checkInDate = checkInDate; }

    public Date getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(Date checkOutDate) { this.checkOutDate = checkOutDate; }

    public int getAdultsCount() { return adultsCount; }
    public void setAdultsCount(int adultsCount) { this.adultsCount = adultsCount; }

    public int getChildrenCount() { return childrenCount; }
    public void setChildrenCount(int childrenCount) { this.childrenCount = childrenCount; }

    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }
}