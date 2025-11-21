package com.example.parkwise.model;

import java.io.Serializable; // <-- IMPORT THIS

public class BookingDetails implements Serializable { // <-- ADD THIS

    // Add this line to resolve the warning
    private static final long serialVersionUID = 1L;

    private long bookingId;
    private String slotName;
    private String slotLocation;
    private String date;
    private String startTime;
    private String endTime;

    // Constructor and Getters remain unchanged
    public BookingDetails(long bookingId, String slotName, String slotLocation, String date, String startTime, String endTime) {
        this.bookingId = bookingId;
        this.slotName = slotName;
        this.slotLocation = slotLocation;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public long getBookingId() { return bookingId; }
    public String getSlotName() { return slotName; }
    public String getSlotLocation() { return slotLocation; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
}