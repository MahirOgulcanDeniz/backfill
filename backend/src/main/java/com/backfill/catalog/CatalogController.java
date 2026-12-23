package com.backfill.catalog;

import com.backfill.catalog.CatalogDtos.DentistSummary;
import com.backfill.catalog.CatalogDtos.TreatmentResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class CatalogController {

    private final CatalogService catalog;

    CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/treatments")
    List<TreatmentResponse> treatments() {
        return catalog.activeTreatments();
    }

    @GetMapping("/dentists")
    List<DentistSummary> dentists(@RequestParam Long treatmentId) {
        return catalog.dentistsOffering(treatmentId);
    }
}
