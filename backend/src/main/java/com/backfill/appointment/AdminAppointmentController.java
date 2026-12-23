package com.backfill.appointment;

import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/appointments")
class AdminAppointmentController {

    private final BookingService bookings;

    AdminAppointmentController(BookingService bookings) {
        this.bookings = bookings;
    }

    @GetMapping
    List<AppointmentResponse> search(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            @RequestParam(required = false) Long dentistId,
            @RequestParam(required = false) AppointmentStatus status) {
        return bookings.search(from, to, dentistId, status);
    }

    @PostMapping("/{id}/cancel")
    AppointmentResponse cancel(@PathVariable Long id) {
        return bookings.cancelAny(id);
    }

    @PostMapping("/{id}/no-show")
    AppointmentResponse markNoShow(@PathVariable Long id) {
        return bookings.markNoShow(id);
    }
}
