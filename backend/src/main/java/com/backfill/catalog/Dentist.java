package com.backfill.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Dentist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private boolean active;

    @ManyToMany
    @JoinTable(name = "dentist_treatment",
            joinColumns = @JoinColumn(name = "dentist_id"),
            inverseJoinColumns = @JoinColumn(name = "treatment_id"))
    private Set<Treatment> treatments = new HashSet<>();

    protected Dentist() {
    }

    public Dentist(String fullName, boolean active, Collection<Treatment> treatments) {
        update(fullName, active, treatments);
    }

    public final void update(String fullName, boolean active, Collection<Treatment> treatments) {
        this.fullName = fullName;
        this.active = active;
        this.treatments.clear();
        this.treatments.addAll(treatments);
    }

    /** False as well when either the dentist or the treatment has been deactivated. */
    public boolean offers(Treatment treatment) {
        return active && treatment.isActive()
                && treatments.stream().anyMatch(own -> own.getId().equals(treatment.getId()));
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean isActive() {
        return active;
    }

    public Set<Treatment> getTreatments() {
        return treatments;
    }
}
