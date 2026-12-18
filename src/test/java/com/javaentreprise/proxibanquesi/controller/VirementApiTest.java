package com.javaentreprise.proxibanquesi.controller;

import com.javaentreprise.proxibanquesi.entity.Client;
import com.javaentreprise.proxibanquesi.entity.CompteCourant;
import com.javaentreprise.proxibanquesi.entity.CompteEpargne;
import com.javaentreprise.proxibanquesi.entity.TypeClient;
import com.javaentreprise.proxibanquesi.repository.ClientRepository;
import com.javaentreprise.proxibanquesi.repository.CompteRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
        virer("B", "A", "500.01").andExpect(status().isConflict());
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void montantNegatifRefuse() throws Exception {
        virer("A", "B", "-1").andExpect(status().isBadRequest());
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void compteInconnuRefuse() throws Exception {
        virer("A", "INCONNU", "10").andExpect(status().isNotFound());
        verifierSoldes("2000.00", "500.00");
    }

    @Test
    void clientRelieASesDeuxComptes() {
        Client client = clientRepository.findById(clientId).orElseThrow();
        assertEquals("A", client.getCompteCourant().getNumero());
        assertEquals("B", client.getCompteEpargne().getNumero());
    }

    @Test
    void crudDesComptes() throws Exception {
        Client nouveau = new Client("Petit", "Lou", null, null, null, null, TypeClient.PARTICULIER);
        long nouveauId = clientRepository.save(nouveau).getId();
        mvc.perform(post("/api/comptes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"numero":"X","type":"COURANT","clientId":%d,"solde":100,"dateOuverture":"2024-01-01"}
                        """.formatted(nouveauId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value("X"));
        mvc.perform(get("/api/comptes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.numero == 'X')]").exists());
        mvc.perform(post("/api/comptes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"numero":"Y","type":"COURANT","clientId":%d,"solde":100,"dateOuverture":"2024-01-01"}
                        """.formatted(nouveauId)))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/comptes/X")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"solde":250.00,"dateOuverture":"2024-01-01"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solde").value(250.00));
        mvc.perform(delete("/api/comptes/X")).andExpect(status().isNoContent());
        mvc.perform(get("/api/comptes/X")).andExpect(status().isNotFound());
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
