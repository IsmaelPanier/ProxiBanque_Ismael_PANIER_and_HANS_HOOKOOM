package com.javaentreprise.proxibanquesi.service;

import com.javaentreprise.proxibanquesi.entity.Client;
import com.javaentreprise.proxibanquesi.entity.Compte;
import com.javaentreprise.proxibanquesi.entity.CompteCourant;
import com.javaentreprise.proxibanquesi.entity.CompteEpargne;
import com.javaentreprise.proxibanquesi.repository.ClientRepository;
import com.javaentreprise.proxibanquesi.repository.CompteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class CompteService {
    private final CompteRepository comptes;
    private final ClientRepository clients;

    public CompteService(CompteRepository comptes, ClientRepository clients) {
        this.comptes = comptes;
        this.clients = clients;
    }

    public List<Compte> lister() {
        return comptes.findAll();
    }

    public Compte consulter(String numero) {
        return comptes.findById(numero).orElseThrow(NoSuchElementException::new);
    }

    public Compte creer(String numero, String type, long clientId, BigDecimal solde,
                        LocalDate dateOuverture) {
        if (numero == null || numero.isBlank() || solde == null || dateOuverture == null) {
            throw new IllegalArgumentException("Compte incomplet");
        }
        if (comptes.existsById(numero)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Numéro déjà utilisé");
        }
        Client client = clients.findById(clientId).orElseThrow(NoSuchElementException::new);
        Compte compte;
        if ("COURANT".equals(type)) {
            CompteCourant courant = new CompteCourant(numero, solde, dateOuverture);
            client.ouvrirCompteCourant(courant);
            compte = courant;
        } else if ("EPARGNE".equals(type)) {
            CompteEpargne epargne = new CompteEpargne(numero, solde, dateOuverture);
            client.ouvrirCompteEpargne(epargne);
            compte = epargne;
        } else {
            throw new IllegalArgumentException("Type de compte inconnu");
        }
        compte.modifier(solde, dateOuverture);
        return comptes.save(compte);
    }

    public Compte modifier(String numero, BigDecimal solde, LocalDate dateOuverture) {
        if (dateOuverture == null) throw new IllegalArgumentException("Date d'ouverture obligatoire");
        Compte compte = consulter(numero);
        compte.modifier(solde, dateOuverture);
        return compte;
    }

    public void supprimer(String numero) {
        Compte compte = consulter(numero);
        compte.getClient().retirerCompte(compte);
        comptes.delete(compte);
    }
}
