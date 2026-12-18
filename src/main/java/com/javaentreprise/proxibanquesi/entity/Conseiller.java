package com.javaentreprise.proxibanquesi.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("CONSEILLER")
public class Conseiller extends Employe {
    private static final int NB_MAX_CLIENTS = 10;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agence_id")
    private Agence agence;

    @OneToMany(mappedBy = "conseiller")
    private List<Client> clients = new ArrayList<>();

    protected Conseiller() {}

    public Conseiller(String nom, String prenom, Agence agence) {
        super(nom, prenom);
        this.agence = agence;
    }

    public void ajouterClient(Client c) {
        if (clients.contains(c)) {
            throw new IllegalStateException("Ce client est déjà suivi par ce conseiller");
        }
        if (clients.size() >= NB_MAX_CLIENTS) {
            throw new IllegalStateException("Le conseiller possède déjà " + NB_MAX_CLIENTS + " clients");
        }
        Conseiller ancien = c.getConseiller();
        if (ancien != null) {
            ancien.retirerClient(c);
        }
        c.setConseiller(this);
        clients.add(c);
    }

    private void retirerClient(Client c) {
        clients.remove(c);
    }

    public Agence getAgence() {
        return agence;
    }

    public List<Client> getClients() {
        return List.copyOf(clients);
    }
}
