package com.javaentreprise.proxibanquesi.repository;

import com.javaentreprise.proxibanquesi.entity.CarteBancaire;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarteBancaireRepository extends JpaRepository<CarteBancaire, String> {
}
