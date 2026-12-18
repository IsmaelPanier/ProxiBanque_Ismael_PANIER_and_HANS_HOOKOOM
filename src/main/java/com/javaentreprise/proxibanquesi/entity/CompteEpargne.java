package com.javaentreprise.proxibanquesi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Compte rémunéré, sans découvert autorisé. */
@Entity
@DiscriminatorValue("EPARGNE")
public class CompteEpargne extends Compte {
    @Column(precision = 5, scale = 4)
    private BigDecimal taux = new BigDecimal("0.03");

    protected CompteEpargne() {}

    public CompteEpargne(String numero, BigDecimal solde, LocalDate dateOuverture) {
        super(numero, solde, dateOuverture);
    }

    public BigDecimal getTaux() {
        return taux;
    }
}
