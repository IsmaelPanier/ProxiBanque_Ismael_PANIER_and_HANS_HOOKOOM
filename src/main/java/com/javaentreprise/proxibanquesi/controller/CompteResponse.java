package com.javaentreprise.proxibanquesi.controller;

import com.javaentreprise.proxibanquesi.entity.Compte;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompteResponse(String numero, BigDecimal solde, LocalDate dateOuverture) {
    static CompteResponse de(Compte compte) {
        return new CompteResponse(compte.getNumero(), compte.getSolde(), compte.getDateOuverture());
    }
}
