package com.javaentreprise.proxibanquesi.entity;

import java.time.LocalDate;

public abstract class Compte {
    private String numero;
    private double solde;
    private LocalDate dateOuverture;

    public void crediter(double montant) {
        throw new UnsupportedOperationException("À implémenter");
    }

    public void debiter(double montant) {
        throw new UnsupportedOperationException("À implémenter");
    }
}
