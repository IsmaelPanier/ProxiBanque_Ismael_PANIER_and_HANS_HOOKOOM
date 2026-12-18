package com.javaentreprise.proxibanquesi.entity;

import java.util.List;

public class Gerant extends Employe {
    // Relation « responsable de » du diagramme.
    private List<Conseiller> conseillers;
}
