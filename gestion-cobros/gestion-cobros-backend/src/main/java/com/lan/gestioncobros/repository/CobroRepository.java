package com.lan.gestioncobros.repository;

import com.lan.gestioncobros.model.Cobro;
import com.lan.gestioncobros.model.EstadoCobro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

import java.time.LocalDateTime;

@Repository
public interface CobroRepository extends JpaRepository<Cobro, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Cobro c WHERE c.id = :id")
    Optional<Cobro> findByIdForUpdate(@Param("id") Long id);

    @Query("""
        SELECT c FROM Cobro c
        WHERE c.cliente.id = :clienteId
        AND (:estado IS NULL OR c.estado = :estado)
        AND (:desde IS NULL OR c.fechaCreacion >= :desde)
        AND (:hasta IS NULL OR c.fechaCreacion <= :hasta)
    """)
    List<Cobro> buscarCobros(
            @Param("clienteId") Long clienteId,
            @Param("estado") EstadoCobro estado,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );
}