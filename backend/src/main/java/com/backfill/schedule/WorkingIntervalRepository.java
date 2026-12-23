package com.backfill.schedule;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface WorkingIntervalRepository extends JpaRepository<WorkingInterval, Long> {

    List<WorkingInterval> findByDentistId(Long dentistId);

    @Modifying
    @Query("delete from WorkingInterval w where w.dentistId = :dentistId")
    void deleteAllOf(Long dentistId);
}
