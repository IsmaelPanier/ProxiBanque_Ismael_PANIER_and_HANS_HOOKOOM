package com.javaentreprise.proxibanquesi.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class CarteBancaire {
    @Id
    private String numero;

    @Enumerated(EnumType.STRING)
    private TypeCarte type;

    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    protected CarteBancaire() {}

    public CarteBancaire(String numero, TypeCarte type) {
        this.numero = numero;
        this.type = type;
    }

    public void desactiver() {
        active = false;
    }

    public String getNumero() {
        return numero;
    }

    public TypeCarte getType() {
        return type;
    }

    public boolean isActive() {
        return active;
    }

    public Client getClient() {
        return client;
    }

    void setClient(Client client) {
        this.client = client;
    }
}
