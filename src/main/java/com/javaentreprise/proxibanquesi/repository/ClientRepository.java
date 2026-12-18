package com.javaentreprise.proxibanquesi.repository;

import com.javaentreprise.proxibanquesi.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
