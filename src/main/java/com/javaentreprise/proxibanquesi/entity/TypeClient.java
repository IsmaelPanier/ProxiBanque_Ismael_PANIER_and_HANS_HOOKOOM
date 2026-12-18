package com.javaentreprise.proxibanquesi.entity;

public enum TypeClient {
    PARTICULIER(5000),
    ENTREPRISE(50000);

    private final double seuilDebit;

    TypeClient(double seuilDebit) {
        this.seuilDebit = seuilDebit;
    }

    public double getSeuilDebit() {
        return seuilDebit;
    }
}
