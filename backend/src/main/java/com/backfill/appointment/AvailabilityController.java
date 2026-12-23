package com.backfill.appointment;

import com.backfill.appointment.AvailabilityService.Slot;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AvailabilityController {

    private final AvailabilityService availability;

    AvailabilityController(AvailabilityService availability) {
        this.availability = availability;
    }

    @GetMapping("/api/availability")
    List<Slot> freeSlots(@RequestParam Long dentistId, @RequestParam Long treatmentId, @RequestParam LocalDate date) {
        return availability.freeSlots(dentistId, treatmentId, date);
    }
}
