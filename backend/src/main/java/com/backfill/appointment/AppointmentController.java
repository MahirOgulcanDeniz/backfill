package com.backfill.appointment;

import com.backfill.appointment.BookingService.BookingResult;
import com.backfill.auth.CurrentUserId;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/appointments")
class AppointmentController {

    private final BookingService bookings;

    AppointmentController(BookingService bookings) {
        this.bookings = bookings;
    }

    @PostMapping
    ResponseEntity<AppointmentResponse> book(
            @CurrentUserId Long patientId, @Valid @RequestBody BookingRequest request) {
        BookingResult result = bookings.book(patientId, request);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.appointment());
    }

    @GetMapping("/mine")
    List<AppointmentResponse> mine(@CurrentUserId Long patientId) {
        return bookings.historyOf(patientId);
    }

    @PostMapping("/{id}/cancel")
    AppointmentResponse cancel(@CurrentUserId Long patientId, @PathVariable Long id) {
        return bookings.cancelOwn(patientId, id);
    }
}
