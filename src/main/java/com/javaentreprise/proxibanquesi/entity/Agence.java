package com.javaentreprise.proxibanquesi.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Agence {
    @Id
    private String id;
    private LocalDate dateCreation;

    @OneToOne
    @JoinColumn(name = "gerant_id")
    private Gerant gerant;

    @OneToMany(mappedBy = "agence")
    private List<Conseiller> conseillers = new ArrayList<>();

    protected Agence() {}

    public Agence(String id, LocalDate dateCreation, Gerant gerant) {
        this.id = id;
        this.dateCreation = dateCreation;
        this.gerant = gerant;
    }

    public String getId() {
        return id;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public Gerant getGerant() {
        return gerant;
    }

    public List<Conseiller> getConseillers() {
        return List.copyOf(conseillers);
    }
}
