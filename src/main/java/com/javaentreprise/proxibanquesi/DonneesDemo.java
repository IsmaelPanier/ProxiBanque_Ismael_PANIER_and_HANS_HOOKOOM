package com.javaentreprise.proxibanquesi;

import com.javaentreprise.proxibanquesi.entity.Client;
import com.javaentreprise.proxibanquesi.entity.CompteCourant;
import com.javaentreprise.proxibanquesi.entity.CompteEpargne;
import com.javaentreprise.proxibanquesi.entity.TypeClient;
import com.javaentreprise.proxibanquesi.repository.ClientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DonneesDemo implements CommandLineRunner {
    private final ClientRepository clientRepository;

    public DonneesDemo(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public void run(String... args) {
        if (clientRepository.count() > 0) {
            return;
        }
        Client client = new Client("Martin", "Camille", "1 rue de la Banque", "75002",
                "Paris", "0100000000", TypeClient.PARTICULIER);
        client.ouvrirCompteCourant(new CompteCourant("C001", new BigDecimal("2000.00"), LocalDate.now()));
        client.ouvrirCompteEpargne(new CompteEpargne("C002", new BigDecimal("5000.00"), LocalDate.now()));
        clientRepository.save(client);
        clientRepository.save(new Client("Bernard", "Alex", null, null,
                null, null, TypeClient.PARTICULIER));
    }
}
