package com.backfill.catalog;

import com.backfill.common.ClinicTime;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Set;

public final class CatalogDtos {

    private CatalogDtos() {
    }

    public record TreatmentResponse(Long id, String name, int durationMinutes, boolean active) {

        static TreatmentResponse from(Treatment treatment) {
            return new TreatmentResponse(
                    treatment.getId(), treatment.getName(), treatment.getDurationMinutes(), treatment.isActive());
        }
    }

    public record TreatmentRequest(
            @NotBlank @Size(max = 100) String name,
            @Positive @Max(480) int durationMinutes,
            @NotNull Boolean active) {

        @AssertTrue(message = "must be a multiple of 15")
        boolean isDurationMinutesOnGrid() {
            return durationMinutes % ClinicTime.SLOT_MINUTES == 0;
        }
    }

    public record DentistSummary(Long id, String fullName) {

        static DentistSummary from(Dentist dentist) {
            return new DentistSummary(dentist.getId(), dentist.getFullName());
        }
    }

    public record DentistResponse(Long id, String fullName, boolean active, List<Long> treatmentIds) {

        static DentistResponse from(Dentist dentist) {
            return new DentistResponse(dentist.getId(), dentist.getFullName(), dentist.isActive(),
                    dentist.getTreatments().stream().map(Treatment::getId).sorted().toList());
        }
    }

    public record DentistRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotNull Boolean active,
            @NotNull Set<@NotNull Long> treatmentIds) {
    }
}
