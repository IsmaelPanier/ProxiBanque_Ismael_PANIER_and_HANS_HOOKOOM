package com.javaentreprise.proxibanquesi.service;

import com.javaentreprise.proxibanquesi.entity.Compte;
import com.javaentreprise.proxibanquesi.repository.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class BanqueService {
    private final CompteRepository compteRepository;

    public BanqueService(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    public Compte consulterCompte(String numero) {
        return compteRepository.findById(numero).orElseThrow();
    }

    /** Les soldes modifiés sont enregistrés par JPA à la fin de la transaction. */
    @Transactional
    public void effectuerVirement(String numeroSource, String numeroDestination, BigDecimal montant) {
        Compte source = consulterCompte(numeroSource);
        Compte destination = consulterCompte(numeroDestination);

        source.debiter(montant);
        destination.crediter(montant);
    }
}
