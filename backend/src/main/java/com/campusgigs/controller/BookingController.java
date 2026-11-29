package com.campusgigs.controller;

import com.campusgigs.dto.BookingActionRequest;
import com.campusgigs.dto.BookingRequest;
import com.campusgigs.dto.BookingResponse;
import com.campusgigs.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getBookings(@RequestParam Long userId) {
        return ResponseEntity.ok(bookingService.getBookingsForUser(userId));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<BookingResponse> completeBooking(
            @PathVariable Long id,
            @Valid @RequestBody BookingActionRequest request) {
        return ResponseEntity.ok(bookingService.completeBooking(id, request.getUserId()));
    }
}
