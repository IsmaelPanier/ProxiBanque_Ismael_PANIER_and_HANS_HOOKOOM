package com.javaentreprise.proxibanquesi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("COURANT")
public class CompteCourant extends Compte {
    @Column(precision = 19, scale = 2)
    private BigDecimal decouvert = new BigDecimal("1000");

    protected CompteCourant() {}

    public CompteCourant(String numero, BigDecimal solde, LocalDate dateOuverture) {
        super(numero, solde, dateOuverture);
    }

    @Override
    protected BigDecimal getDecouvertAutorise() {
        return decouvert;
    }

    public BigDecimal getDecouvert() {
        return decouvert;
    }
}
