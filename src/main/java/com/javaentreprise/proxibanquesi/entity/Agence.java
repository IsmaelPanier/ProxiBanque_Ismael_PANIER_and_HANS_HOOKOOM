package com.javaentreprise.proxibanquesi.entity;

import java.time.LocalDate;
import java.util.List;

public class Agence {
    private String id;
    private LocalDate dateCreation;

    // Associations du diagramme.
    private Gerant gerant;
    private List<Conseiller> conseillers;
}
