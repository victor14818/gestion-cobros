package com.lan.gestioncobros.service;

import com.lan.gestioncobros.dto.*;
import com.lan.gestioncobros.model.*;
import com.lan.gestioncobros.repository.*;
import com.lan.gestioncobros.exception.BusinessException;
import com.lan.gestioncobros.exception.NotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CobroServiceTest {

    @Mock
    private CobroRepository cobroRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private CobroAsyncService cobroAsyncService;

    @Mock
    private CobroProcessor cobroProcessor;

    @InjectMocks
    private CobroService cobroService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registrarCobro_deberiaFallar_siMontoEsInvalido() {
        CobroRequest request = new CobroRequest();
        request.setMonto(0.0);

        assertThrows(BusinessException.class, () -> {
            cobroService.registrarCobro(request);
        });
    }

    @Test
    void registrarCobro_deberiaFallar_siClienteNoExiste() {
        CobroRequest request = new CobroRequest();
        request.setMonto(100.0);
        request.setClienteId(1L);

        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> {
            cobroService.registrarCobro(request);
        });
    }

    @Test
    void registrarCobro_deberiaCrearYGuardarCobroCorrectamente() {
        CobroRequest request = new CobroRequest();
        request.setMonto(100.0);
        request.setClienteId(1L);
        request.setMoneda("GTQ");

        Cliente cliente = new Cliente();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(cobroRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Cobro resultado = cobroService.registrarCobro(request);

        assertEquals(100.0, resultado.getMonto());
        assertEquals("GTQ", resultado.getMoneda());
        assertEquals(EstadoCobro.PENDIENTE, resultado.getEstado());
        assertNotNull(resultado.getFechaCreacion());

        verify(cobroRepository).save(any(Cobro.class));
    }

    @Test
    void procesarCobro_deberiaFallar_siNoExiste() {
        when(cobroRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> {
            cobroService.procesarCobro(1L);
        });
    }

    @Test
    void procesarCobro_deberiaFallar_siEstadoNoEsPendiente() {
        Cobro cobro = new Cobro();
        cobro.setEstado(EstadoCobro.PROCESADO);

        when(cobroRepository.findById(1L)).thenReturn(Optional.of(cobro));

        assertThrows(IllegalStateException.class, () -> {
            cobroService.procesarCobro(1L);
        });
    }

    @Test
    void procesarCobro_deberiaProcesarYGuardar() {
        Cobro cobro = new Cobro();
        cobro.setEstado(EstadoCobro.PENDIENTE);

        when(cobroRepository.findById(1L)).thenReturn(Optional.of(cobro));

        cobroService.procesarCobro(1L);

        verify(cobroProcessor).procesar(cobro);
        verify(cobroRepository).save(cobro);
    }

    @Test
    void procesarLote_todosProcesados() {
        List<Long> ids = List.of(1L, 2L, 3L);

        when(cobroAsyncService.procesarCobroAsync(any()))
            .thenReturn(CompletableFuture.completedFuture(EstadoCobro.PROCESADO));

        ProcesarLoteResponse response = cobroService.procesarLote(ids);

        assertEquals(3, response.getTotal());
        assertEquals(3, response.getProcesados());
        assertEquals(0, response.getFallidos());
    }

    @Test
    void procesarLote_algunosFallidos() {
        List<Long> ids = List.of(1L, 2L);

        when(cobroAsyncService.procesarCobroAsync(1L))
            .thenReturn(CompletableFuture.completedFuture(EstadoCobro.PROCESADO));

        when(cobroAsyncService.procesarCobroAsync(2L))
            .thenReturn(CompletableFuture.completedFuture(EstadoCobro.FALLIDO));

        ProcesarLoteResponse response = cobroService.procesarLote(ids);

        assertEquals(2, response.getTotal());
        assertEquals(1, response.getProcesados());
        assertEquals(1, response.getFallidos());
    }

    @Test
    void procesarLote_conExcepcionCuentaComoFallido() {
        List<Long> ids = List.of(1L);

        CompletableFuture<EstadoCobro> failedFuture = new CompletableFuture<>();
        failedFuture.completeExceptionally(new RuntimeException());

        when(cobroAsyncService.procesarCobroAsync(1L))
            .thenReturn(failedFuture);

        ProcesarLoteResponse response = cobroService.procesarLote(ids);

        assertEquals(1, response.getTotal());
        assertEquals(0, response.getProcesados());
        assertEquals(1, response.getFallidos());
    }
}