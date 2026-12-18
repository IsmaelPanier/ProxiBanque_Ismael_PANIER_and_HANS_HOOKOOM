package com.javaentreprise.proxibanquesi.controller;

import java.math.BigDecimal;

public record VirementRequest(String numeroSource, String numeroDestination, BigDecimal montant) {
}
