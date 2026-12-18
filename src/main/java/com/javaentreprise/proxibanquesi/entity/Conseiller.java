package com.javaentreprise.proxibanquesi.entity;

import java.util.List;

public class Conseiller extends Employe {
    private Agence agence;
    private List<Client> clients;

    public void ajouterClient(Client c) {
        throw new UnsupportedOperationException("À implémenter");
    }
}
