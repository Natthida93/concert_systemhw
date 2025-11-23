package com.project.concert.model;

import com.project.concert.model.Booking;
import java.time.LocalDateTime;

public class BookingHistory{

    private String concertTitle; // changed from concertName
    private String seatNumber;
    private String status;
    private LocalDateTime bookingTime;

    public BookingHistory(Booking booking) {
        this.concertTitle = booking.getConcert().getTitle(); // use getTitle()
        this.seatNumber = booking.getSeatNumber();
        this.status = booking.getStatus();
        this.bookingTime = booking.getBookingTime();
    }

    // Getters
    public String getConcertTitle() {
        return concertTitle;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }
}