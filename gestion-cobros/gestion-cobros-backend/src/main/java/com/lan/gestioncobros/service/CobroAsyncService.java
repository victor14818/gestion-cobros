package com.lan.gestioncobros.service;

import com.lan.gestioncobros.model.Cobro;
import com.lan.gestioncobros.model.EstadoCobro;
import com.lan.gestioncobros.repository.CobroRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Async;

import java.util.concurrent.CompletableFuture;

@Service
public class CobroAsyncService {

    private final CobroRepository cobroRepository;
    private final CobroProcessor cobroProcessor;

    public CobroAsyncService(CobroRepository cobroRepository,
                             CobroProcessor cobroProcessor) {
        this.cobroRepository = cobroRepository;
        this.cobroProcessor = cobroProcessor;
    }

    @Async("cobroExecutor")
    @Transactional
    public CompletableFuture<EstadoCobro> procesarCobroAsync(Long id) {

        try {
            Cobro cobro = cobroRepository.findByIdForUpdate(id).orElse(null);

            if (cobro == null) {
                return CompletableFuture.completedFuture(EstadoCobro.FALLIDO);
            }

            // Idempotencia
            if (cobro.getEstado() != EstadoCobro.PENDIENTE) {
                return CompletableFuture.completedFuture(cobro.getEstado());
            }

            EstadoCobro resultado = cobroProcessor.procesar(cobro);

            cobroRepository.save(cobro);

            return CompletableFuture.completedFuture(resultado);
        } catch (Exception e) {
            return CompletableFuture.completedFuture(EstadoCobro.FALLIDO);
        }
    }
}