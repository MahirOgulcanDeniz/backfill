package com.backfill.schedule;

import com.backfill.schedule.ScheduleDtos.TimeOffRequest;
import com.backfill.schedule.ScheduleDtos.TimeOffResponse;
import com.backfill.schedule.ScheduleDtos.WorkingHoursRequest;
import com.backfill.schedule.ScheduleDtos.WorkingHoursResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dentists/{dentistId}")
class AdminScheduleController {

    private final ScheduleService schedule;

    AdminScheduleController(ScheduleService schedule) {
        this.schedule = schedule;
    }

    @GetMapping("/working-hours")
    WorkingHoursResponse workingHours(@PathVariable Long dentistId) {
        return schedule.workingHours(dentistId);
    }

    @PutMapping("/working-hours")
    WorkingHoursResponse replaceWorkingHours(
            @PathVariable Long dentistId, @Valid @RequestBody WorkingHoursRequest request) {
        return schedule.replaceWorkingHours(dentistId, request);
    }

    @GetMapping("/time-off")
    List<TimeOffResponse> timeOff(@PathVariable Long dentistId) {
        return schedule.upcomingTimeOff(dentistId);
    }

    @PostMapping("/time-off")
    @ResponseStatus(HttpStatus.CREATED)
    TimeOffResponse addTimeOff(@PathVariable Long dentistId, @Valid @RequestBody TimeOffRequest request) {
        return schedule.addTimeOff(dentistId, request);
    }

    @DeleteMapping("/time-off/{timeOffId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteTimeOff(@PathVariable Long dentistId, @PathVariable Long timeOffId) {
        schedule.deleteTimeOff(dentistId, timeOffId);
    }
}
