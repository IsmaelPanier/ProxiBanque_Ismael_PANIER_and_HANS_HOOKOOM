package com.javaentreprise.proxibanquesi.controller;

import com.javaentreprise.proxibanquesi.entity.Client;
import com.javaentreprise.proxibanquesi.entity.CompteCourant;
import com.javaentreprise.proxibanquesi.entity.CompteEpargne;
import com.javaentreprise.proxibanquesi.entity.TypeClient;
import com.javaentreprise.proxibanquesi.repository.ClientRepository;
import com.javaentreprise.proxibanquesi.repository.CompteRepository;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Parcours complet : requête HTTP, service, Hibernate puis relecture dans H2. */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:proxibanque-test",
        "spring.jpa.hibernate.ddl-auto=create-drop"})
class VirementApiTest {
    @Autowired WebApplicationContext context;
    @Autowired ClientRepository clientRepository;
    @Autowired CompteRepository compteRepository;
    private MockMvc mvc;
    private long clientId;

    @BeforeEach
    void preparerComptes() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        clientRepository.deleteAll();
        Client client = new Client("Martin", "Camille", null, null, null, null, TypeClient.PARTICULIER);
        client.ouvrirCompteCourant(new CompteCourant("A", new BigDecimal("2000.00"), LocalDate.now()));
        client.ouvrirCompteEpargne(new CompteEpargne("B", new BigDecimal("500.00"), LocalDate.now()));
        clientId = clientRepository.save(client).getId();
    }

    @Test
    void virementValideEnregistreDansH2() throws Exception {
        virer("A", "B", "300.00").andExpect(status().isOk());
        verifierSoldes("1700.00", "800.00");
        mvc.perform(get("/api/comptes/A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solde").value(1700.00));
    }

    @Test
    void virementRefuseConserveLesSoldes() throws Exception {
        assertThrows(ServletException.class, () -> virer("B", "A", "500.01"));
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void montantNegatifRefuse() throws Exception {
        assertThrows(ServletException.class, () -> virer("A", "B", "-1"));
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void compteInconnuRefuse() throws Exception {
        assertThrows(ServletException.class, () -> virer("A", "INCONNU", "10"));
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void clientRelieASesDeuxComptes() {
        Client client = clientRepository.findById(clientId).orElseThrow();
        assertEquals("A", client.getCompteCourant().getNumero());
        assertEquals("B", client.getCompteEpargne().getNumero());
    }

    private ResultActions virer(String source, String destination, String montant) throws Exception {
        return mvc.perform(post("/api/virements")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"numeroSource": "%s", "numeroDestination": "%s", "montant": %s}
                        """.formatted(source, destination, montant)));
    }

    private void verifierSoldes(String soldeA, String soldeB) {
        assertEquals(new BigDecimal(soldeA), compteRepository.findById("A").orElseThrow().getSolde());
        assertEquals(new BigDecimal(soldeB), compteRepository.findById("B").orElseThrow().getSolde());
    }
}
