package com.lan.gestioncobros.service;

import com.lan.gestioncobros.model.*;
import com.lan.gestioncobros.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CobroAsyncServiceTest {

    @Mock
    private CobroRepository cobroRepository;

    @Mock
    private CobroProcessor cobroProcessor;

    @InjectMocks
    private CobroAsyncService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void procesarCobroAsync_deberiaRetornarFallido_siNoExiste() {
        when(cobroRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        CompletableFuture<EstadoCobro> future = service.procesarCobroAsync(1L);

        EstadoCobro resultado = future.join();

        assertEquals(EstadoCobro.FALLIDO, resultado);
        verify(cobroProcessor, never()).procesar(any());
        verify(cobroRepository, never()).save(any());
    }

    @Test
    void procesarCobroAsync_deberiaRetornarEstadoExistente_siNoEsPendiente() {
        Cobro cobro = new Cobro();
        cobro.setEstado(EstadoCobro.PROCESADO);

        when(cobroRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cobro));

        CompletableFuture<EstadoCobro> future = service.procesarCobroAsync(1L);

        EstadoCobro resultado = future.join();

        assertEquals(EstadoCobro.PROCESADO, resultado);
        verify(cobroProcessor, never()).procesar(any());
        verify(cobroRepository, never()).save(any());
    }

    @Test
    void procesarCobroAsync_deberiaProcesarYGuardar() {
        Cobro cobro = new Cobro();
        cobro.setEstado(EstadoCobro.PENDIENTE);

        when(cobroRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cobro));
        when(cobroProcessor.procesar(cobro)).thenReturn(EstadoCobro.PROCESADO);

        CompletableFuture<EstadoCobro> future = service.procesarCobroAsync(1L);

        EstadoCobro resultado = future.join();

        assertEquals(EstadoCobro.PROCESADO, resultado);
        verify(cobroProcessor).procesar(cobro);
        verify(cobroRepository).save(cobro);
    }

    @Test
    void procesarCobroAsync_deberiaRetornarFallido_siHayExcepcion() {
        Cobro cobro = new Cobro();
        cobro.setEstado(EstadoCobro.PENDIENTE);

        when(cobroRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cobro));
        when(cobroProcessor.procesar(any())).thenThrow(new RuntimeException());

        CompletableFuture<EstadoCobro> future = service.procesarCobroAsync(1L);

        EstadoCobro resultado = future.join();

        assertEquals(EstadoCobro.FALLIDO, resultado);
        verify(cobroRepository, never()).save(any());
    }
}