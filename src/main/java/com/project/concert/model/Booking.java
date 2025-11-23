package com.project.concert.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "booking",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "concert_id"})
)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "concert_id", nullable = false)
    private Concert concert;

    @Column(name = "booking_time")
    private LocalDateTime bookingTime;

    @Column(name = "seat_number")
    private String seatNumber;

    @Column(name = "status")
    private String status; // e.g., "Pending", "Paid"

    @Column(name = "payment_proof")
    private String paymentProof; // path or filename of uploaded image

    // Auto-set booking time before saving
    @PrePersist
    protected void onCreate() {
        this.bookingTime = LocalDateTime.now();
    }

    // === GETTERS ===
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Concert getConcert() {
        return concert;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public String getStatus() {
        return status;
    }


    // === SETTERS ===
    public void setId(Long id) {
        this.id = id;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setConcert(Concert concert) {
        this.concert = concert;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPaymentProof(String paymentProof) {
        this.paymentProof = paymentProof;
    }
}
