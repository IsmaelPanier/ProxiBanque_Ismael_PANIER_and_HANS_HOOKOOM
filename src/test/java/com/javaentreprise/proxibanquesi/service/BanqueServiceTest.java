package com.javaentreprise.proxibanquesi.service;

import com.javaentreprise.proxibanquesi.entity.Compte;
import com.javaentreprise.proxibanquesi.entity.CompteCourant;
import com.javaentreprise.proxibanquesi.entity.CompteEpargne;
import com.javaentreprise.proxibanquesi.repository.CompteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BanqueServiceTest {
    private final CompteRepository repository = mock(CompteRepository.class);
    private final BanqueService service = new BanqueService(repository);
    private Compte courant;
    private Compte epargne;

    @BeforeEach
    void preparerComptes() {
        courant = new CompteCourant("C001", new BigDecimal("2000.00"), LocalDate.now());
        epargne = new CompteEpargne("C002", new BigDecimal("500.00"), LocalDate.now());
        when(repository.findById("C001")).thenReturn(Optional.of(courant));
        when(repository.findById("C002")).thenReturn(Optional.of(epargne));
    }

    @Test
    void virementValide() {
        virer("C001", "C002", "300.00");
        verifierSoldes("1700.00", "800.00");
    }

    @Test
    void compteCourantPeutAtteindreSonDecouvert() {
        virer("C001", "C002", "3000.00");
        verifierSoldes("-1000.00", "3500.00");
    }

    @Test
    void decouvertDepasseRefuse() {
        assertThrows(IllegalStateException.class, () -> virer("C001", "C002", "3000.01"));
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void compteEpargneSansDecouvert() {
        assertThrows(IllegalStateException.class, () -> virer("C002", "C001", "500.01"));
        verifierSoldes("2000.00", "500.00");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-10", "1.001"})
    void montantInvalideRefuse(String montant) {
        assertThrows(IllegalArgumentException.class, () -> virer("C001", "C002", montant));
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void montantAbsentRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.effectuerVirement("C001", "C002", null));
    }

    @Test
    void virementVersLeMemeCompteNeChangeRien() {
        virer("C001", "C001", "10");
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void compteInconnuRefuse() {
        assertThrows(NoSuchElementException.class, () -> virer("C001", "INCONNU", "10"));
        verifierSoldes("2000.00", "500.00");
    }

    private void virer(String source, String destination, String montant) {
        service.effectuerVirement(source, destination, new BigDecimal(montant));
    }

    private void verifierSoldes(String soldeCourant, String soldeEpargne) {
        assertEquals(new BigDecimal(soldeCourant), courant.getSolde());
        assertEquals(new BigDecimal(soldeEpargne), epargne.getSolde());
    }
}
