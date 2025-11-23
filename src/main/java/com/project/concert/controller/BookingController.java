package com.project.concert.controller;

import com.project.concert.model.Booking;
import com.project.concert.model.Concert;
import com.project.concert.model.Payment;
import com.project.concert.model.User;
import com.project.concert.repository.BookingRepository;
import com.project.concert.repository.ConcertRepository;
import com.project.concert.repository.UserRepository;
import com.project.concert.repository.PaymentRepository;
import com.project.concert.service.BookingService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConcertRepository concertRepository;

    @Autowired
    private PaymentRepository paymentRepository;  // ✅ NEW

    /** -----------------------------------------------------------
     *  1️⃣ CREATE NEW BOOKING
     * -----------------------------------------------------------*/
    @PostMapping
    public ResponseEntity<?> bookConcert(@RequestBody Map<String, Object> request) {
        try {
            String email = request.get("userEmail").toString();
            Long concertId = Long.valueOf(request.get("concertId").toString());

            Optional<User> userOpt = userRepository.findByEmail(email);
            Optional<Concert> concertOpt = concertRepository.findById(concertId);

            if (userOpt.isEmpty() || concertOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Invalid user or concert ID.");
            }

            User user = userOpt.get();
            Concert concert = concertOpt.get();

            if (concert.getAvailableSeats() <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Sorry, this concert is fully booked.");
            }

            Optional<Booking> existingBooking = bookingRepository.findByUserAndConcert(user, concert);
            if (existingBooking.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("You have already booked this concert.");
            }

            Booking booking = new Booking();
            booking.setUser(user);
            booking.setConcert(concert);
            booking.setSeatNumber(generateRandomSeat());
            booking.setStatus("Pending");

            bookingRepository.save(booking);

            concert.setAvailableSeats(concert.getAvailableSeats() - 1);
            concertRepository.save(concert);

            return ResponseEntity.status(HttpStatus.CREATED).body(booking);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Booking failed: " + e.getMessage());
        }
    }

    /** -----------------------------------------------------------
     *  2️⃣ GET ALL BOOKINGS (ADMIN)
     * -----------------------------------------------------------*/
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        try {
            return ResponseEntity.ok(bookingRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /** -----------------------------------------------------------
     *  3️⃣ UPDATE PAYMENT STATUS (ADMIN)
     * -----------------------------------------------------------*/
    @PutMapping("/{id}/payment")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String newStatus = body.get("status");
            Optional<Booking> bookingOpt = bookingRepository.findById(id);

            if (bookingOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not found.");
            }

            Booking booking = bookingOpt.get();
            booking.setStatus(newStatus);
            bookingRepository.save(booking);

            return ResponseEntity.ok("Payment status updated.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error updating payment: " + e.getMessage());
        }
    }

    /** -----------------------------------------------------------
     *  4️⃣ DELETE BOOKING + PAYMENT (ADMIN)
     * -----------------------------------------------------------*/
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findById(id);

            if (bookingOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not found.");
            }

            Booking booking = bookingOpt.get();
            Concert concert = booking.getConcert();

            // ❗ Return seat to concert (SQL update)
            concert.setAvailableSeats(concert.getAvailableSeats() + 1);
            concertRepository.save(concert);

            // ❗ Delete payment first (if exists)
            Optional<Payment> paymentOpt = paymentRepository.findByUserAndConcert(
                    booking.getUser(),
                    booking.getConcert()
            );

            paymentOpt.ifPresent(payment -> paymentRepository.delete(payment));

            // ❗ Delete booking
            bookingRepository.deleteById(id);

            return ResponseEntity.ok("Booking + payment deleted.");

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error deleting booking: " + e.getMessage());
        }
    }

    /** -----------------------------------------------------------
     *  5️⃣ USER BOOKING HISTORY
     * -----------------------------------------------------------*/
    @GetMapping("/history/{userEmail}")
    public ResponseEntity<?> getUserBookingHistory(@PathVariable String userEmail) {
        try {
            Optional<User> userOpt = userRepository.findByEmail(userEmail);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
            }

            List<Booking> bookings = bookingRepository.findByUser(userOpt.get());

            List<Map<String, Object>> history = new ArrayList<>();
            for (Booking b : bookings) {
                Map<String, Object> item = new HashMap<>();
                item.put("concertName", b.getConcert().getTitle());
                item.put("seatNumber", b.getSeatNumber());
                item.put("status", b.getStatus());
                item.put("price", b.getConcert().getPrice());
                history.add(item);
            }

            return ResponseEntity.ok(history);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching booking history: " + e.getMessage());
        }
    }

    /** -----------------------------------------------------------
     *  HELPER: RANDOM SEAT GENERATOR
     * -----------------------------------------------------------*/
    private String generateRandomSeat() {
        Random random = new Random();
        char row = (char) ('A' + random.nextInt(6));
        int seatNum = random.nextInt(20) + 1;
        return row + String.valueOf(seatNum);
    }
}
