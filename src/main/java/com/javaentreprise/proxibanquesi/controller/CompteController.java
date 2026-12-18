package com.javaentreprise.proxibanquesi.controller;

import com.javaentreprise.proxibanquesi.service.CompteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/comptes")
public class CompteController {
    private final CompteService service;

    public CompteController(CompteService service) {
        this.service = service;
    }

    public record CreerCompte(String numero, String type, Long clientId, BigDecimal solde,
                             LocalDate dateOuverture) {}
    public record ModifierCompte(BigDecimal solde, LocalDate dateOuverture) {}

    @GetMapping
    public List<CompteResponse> lister() {
        return service.lister().stream().map(CompteResponse::de).toList();
    }

    @GetMapping("/{numero}")
    public CompteResponse consulter(@PathVariable String numero) {
        return CompteResponse.de(service.consulter(numero));
    }

    @PostMapping
    public ResponseEntity<CompteResponse> creer(@RequestBody CreerCompte requete) {
        if (requete == null || requete.clientId() == null) {
            throw new IllegalArgumentException("Client obligatoire");
        }
        CompteResponse compte = CompteResponse.de(service.creer(requete.numero(), requete.type(),
                requete.clientId(), requete.solde(), requete.dateOuverture()));
        return ResponseEntity.created(URI.create("/api/comptes/" + compte.numero())).body(compte);
    }

    @PutMapping("/{numero}")
    public CompteResponse modifier(@PathVariable String numero, @RequestBody ModifierCompte requete) {
        if (requete == null) throw new IllegalArgumentException("Compte incomplet");
        return CompteResponse.de(service.modifier(numero, requete.solde(), requete.dateOuverture()));
    }

    @DeleteMapping("/{numero}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable String numero) {
        service.supprimer(numero);
    }
}
