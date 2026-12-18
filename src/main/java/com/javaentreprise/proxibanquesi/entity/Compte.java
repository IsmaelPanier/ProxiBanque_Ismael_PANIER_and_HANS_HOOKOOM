package com.javaentreprise.proxibanquesi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_compte")
// Un client possède au plus un compte de chaque type.
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"client_id", "type_compte"}))
public abstract class Compte {
    @Id
    private String numero;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal solde;

    @Column(nullable = false)
    private LocalDate dateOuverture;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    // Verrou optimiste : deux virements simultanés ne peuvent pas s'écraser.
    @Version
    private Long version;

    protected Compte() {}

    protected Compte(String numero, BigDecimal solde, LocalDate dateOuverture) {
        this.numero = numero;
        this.solde = solde;
        this.dateOuverture = dateOuverture;
    }

    public void crediter(BigDecimal montant) {
        verifierMontant(montant);
        solde = solde.add(montant);
    }

    public void debiter(BigDecimal montant) {
        verifierMontant(montant);
        BigDecimal nouveauSolde = solde.subtract(montant);
        if (nouveauSolde.compareTo(getDecouvertAutorise().negate()) < 0) {
            throw new IllegalStateException("Solde insuffisant sur le compte " + numero);
        }
        solde = nouveauSolde;
    }

    protected BigDecimal getDecouvertAutorise() {
        return BigDecimal.ZERO;
    }

    private static void verifierMontant(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif");
        }
        if (montant.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Le montant ne peut pas avoir plus de deux décimales");
        }
    }

    public String getNumero() {
        return numero;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public LocalDate getDateOuverture() {
        return dateOuverture;
    }

    public void modifier(BigDecimal solde, LocalDate dateOuverture) {
        if (solde == null || solde.scale() > 2 ||
                solde.compareTo(getDecouvertAutorise().negate()) < 0) {
            throw new IllegalArgumentException("Solde invalide");
        }
        this.solde = solde;
        this.dateOuverture = dateOuverture;
    }

    public Client getClient() {
        return client;
    }

    void setClient(Client client) {
        this.client = client;
    }
}
