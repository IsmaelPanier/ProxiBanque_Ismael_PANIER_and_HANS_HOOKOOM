package com.javaentreprise.proxibanquesi.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Client {
    private static final int NB_MAX_CARTES = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String nom;
    private String prenom;
    private String adresse;
    private String codePostal;
    private String ville;
    private String telephone;

    @Enumerated(EnumType.STRING)
    private TypeClient type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conseiller_id")
    private Conseiller conseiller;

    @OneToOne(mappedBy = "client", cascade = CascadeType.ALL)
    private CompteCourant compteCourant;

    @OneToOne(mappedBy = "client", cascade = CascadeType.ALL)
    private CompteEpargne compteEpargne;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    private List<CarteBancaire> cartes = new ArrayList<>();

    protected Client() {}

    public Client(String nom, String prenom, String adresse, String codePostal,
                  String ville, String telephone, TypeClient type) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.codePostal = codePostal;
        this.ville = ville;
        this.telephone = telephone;
        this.type = type;
    }

    public void ouvrirCompteCourant(CompteCourant compte) {
        if (compteCourant != null) {
            throw new IllegalStateException("Le client possède déjà un compte courant");
        }
        compte.setClient(this);
        compteCourant = compte;
    }

    public void ouvrirCompteEpargne(CompteEpargne compte) {
        if (compteEpargne != null) {
            throw new IllegalStateException("Le client possède déjà un compte épargne");
        }
        compte.setClient(this);
        compteEpargne = compte;
    }

    public void ajouterCarte(CarteBancaire carte) {
        if (cartes.size() >= NB_MAX_CARTES) {
            throw new IllegalStateException("Le client possède déjà " + NB_MAX_CARTES + " cartes");
        }
        carte.setClient(this);
        cartes.add(carte);
    }

    public long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public String getVille() {
        return ville;
    }

    public String getTelephone() {
        return telephone;
    }

    public TypeClient getType() {
        return type;
    }

    public Conseiller getConseiller() {
        return conseiller;
    }

    void setConseiller(Conseiller conseiller) {
        this.conseiller = conseiller;
    }

    public CompteCourant getCompteCourant() {
        return compteCourant;
    }

    public CompteEpargne getCompteEpargne() {
        return compteEpargne;
    }

    public List<CarteBancaire> getCartes() {
        return List.copyOf(cartes);
    }

    public void retirerCompte(Compte compte) {
        if (compte == compteCourant) compteCourant = null;
        if (compte == compteEpargne) compteEpargne = null;
    }
}
