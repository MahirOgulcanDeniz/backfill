package com.backfill.catalog;

import com.backfill.catalog.CatalogDtos.DentistRequest;
import com.backfill.catalog.CatalogDtos.DentistResponse;
import com.backfill.catalog.CatalogDtos.TreatmentRequest;
import com.backfill.catalog.CatalogDtos.TreatmentResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
class AdminCatalogController {

    private final CatalogService catalog;

    AdminCatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/treatments")
    List<TreatmentResponse> treatments() {
        return catalog.allTreatments();
    }

    @PostMapping("/treatments")
    @ResponseStatus(HttpStatus.CREATED)
    TreatmentResponse createTreatment(@Valid @RequestBody TreatmentRequest request) {
        return catalog.createTreatment(request);
    }

    @PutMapping("/treatments/{id}")
    TreatmentResponse updateTreatment(@PathVariable Long id, @Valid @RequestBody TreatmentRequest request) {
        return catalog.updateTreatment(id, request);
    }

    @GetMapping("/dentists")
    List<DentistResponse> dentists() {
        return catalog.allDentists();
    }

    @PostMapping("/dentists")
    @ResponseStatus(HttpStatus.CREATED)
    DentistResponse createDentist(@Valid @RequestBody DentistRequest request) {
        return catalog.createDentist(request);
    }

    @PutMapping("/dentists/{id}")
    DentistResponse updateDentist(@PathVariable Long id, @Valid @RequestBody DentistRequest request) {
        return catalog.updateDentist(id, request);
    }
}
