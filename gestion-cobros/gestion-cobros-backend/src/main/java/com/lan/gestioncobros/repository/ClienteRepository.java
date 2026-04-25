package com.lan.gestioncobros.repository;

import com.lan.gestioncobros.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import java.time.LocalDateTime;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCui(String cui);

}