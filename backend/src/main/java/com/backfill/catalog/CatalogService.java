package com.backfill.catalog;

import com.backfill.catalog.CatalogDtos.DentistRequest;
import com.backfill.catalog.CatalogDtos.DentistResponse;
import com.backfill.catalog.CatalogDtos.DentistSummary;
import com.backfill.catalog.CatalogDtos.TreatmentRequest;
import com.backfill.catalog.CatalogDtos.TreatmentResponse;
import com.backfill.common.ApiException;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CatalogService {

    private final TreatmentRepository treatments;
    private final DentistRepository dentists;

    CatalogService(TreatmentRepository treatments, DentistRepository dentists) {
        this.treatments = treatments;
        this.dentists = dentists;
    }

    @Transactional(readOnly = true)
    public List<TreatmentResponse> activeTreatments() {
        return treatments.findByActiveTrueOrderByName().stream().map(TreatmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TreatmentResponse> allTreatments() {
        return treatments.findAllByOrderByName().stream().map(TreatmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<DentistSummary> dentistsOffering(Long treatmentId) {
        return dentists.findActiveOffering(treatmentId).stream().map(DentistSummary::from).toList();
    }

    @Transactional(readOnly = true)
    public List<DentistResponse> allDentists() {
        return dentists.findAllByOrderByFullName().stream().map(DentistResponse::from).toList();
    }

    public TreatmentResponse createTreatment(TreatmentRequest request) {
        Treatment treatment = new Treatment(request.name().strip(), request.durationMinutes(), request.active());
        return TreatmentResponse.from(treatments.save(treatment));
    }

    public TreatmentResponse updateTreatment(Long id, TreatmentRequest request) {
        Treatment treatment = treatments.findById(id).orElseThrow(() -> ApiException.notFound("Treatment"));
        treatment.update(request.name().strip(), request.durationMinutes(), request.active());
        return TreatmentResponse.from(treatment);
    }

    public DentistResponse createDentist(DentistRequest request) {
        Dentist dentist = new Dentist(request.fullName().strip(), request.active(), load(request.treatmentIds()));
        return DentistResponse.from(dentists.save(dentist));
    }

    public DentistResponse updateDentist(Long id, DentistRequest request) {
        Dentist dentist = dentists.findByIdForUpdate(id).orElseThrow(() -> ApiException.notFound("Dentist"));
        dentist.update(request.fullName().strip(), request.active(), load(request.treatmentIds()));
        return DentistResponse.from(dentist);
    }

    private List<Treatment> load(Set<Long> ids) {
        List<Treatment> found = treatments.findAllById(ids);
        if (found.size() != ids.size()) {
            throw ApiException.notFound("Treatment");
        }
        return found;
    }
}
