package com.javaentreprise.proxibanquesi.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("GERANT")
public class Gerant extends Employe {
    // Relation « responsable de » du diagramme.
    @OneToMany
    @JoinColumn(name = "gerant_id")
    private List<Conseiller> conseillers = new ArrayList<>();

    protected Gerant() {}

    public Gerant(String nom, String prenom) {
        super(nom, prenom);
    }

    public List<Conseiller> getConseillers() {
        return conseillers;
    }
}
