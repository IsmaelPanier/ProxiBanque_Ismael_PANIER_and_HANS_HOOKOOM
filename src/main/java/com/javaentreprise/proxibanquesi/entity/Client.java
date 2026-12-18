package com.javaentreprise.proxibanquesi.entity;

import java.util.List;

public class Client {
    private long id;
    private String nom;
    private String prenom;
    private String adresse;
    private String codePostal;
    private String ville;
    private String telephone;
    private TypeClient type;

    private Conseiller conseiller;
    private List<CompteCourant> comptesCourants;
    private List<CompteEpargne> comptesEpargne;
    private List<CarteBancaire> cartes;
}
