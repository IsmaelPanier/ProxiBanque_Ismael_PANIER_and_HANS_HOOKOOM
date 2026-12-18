package com.javaentreprise.proxibanquesi.controller;

import com.javaentreprise.proxibanquesi.service.BanqueService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BanqueController {
    private final BanqueService banqueService;

    public BanqueController(BanqueService banqueService) {
        this.banqueService = banqueService;
    }

    @PostMapping("/virements")
    public String effectuerVirement(@RequestBody VirementRequest request) {
        banqueService.effectuerVirement(
                request.numeroSource(), request.numeroDestination(), request.montant());
        return "Virement effectué";
    }
}
