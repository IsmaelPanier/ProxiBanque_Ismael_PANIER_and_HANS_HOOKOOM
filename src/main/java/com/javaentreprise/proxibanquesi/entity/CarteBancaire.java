package com.javaentreprise.proxibanquesi.entity;

public class CarteBancaire {
    private String numero;
    private TypeCarte type;
    private boolean active;

    public void desactiver() {
        throw new UnsupportedOperationException("À implémenter");
    }
}
