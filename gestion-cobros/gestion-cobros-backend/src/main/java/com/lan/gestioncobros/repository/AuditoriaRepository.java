package com.lan.gestioncobros.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.lan.gestioncobros.model.Auditoria;

import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findTop10ByOrderByIdDesc();

}