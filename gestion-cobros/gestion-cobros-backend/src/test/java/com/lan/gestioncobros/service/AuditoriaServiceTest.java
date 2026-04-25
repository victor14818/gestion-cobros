package com.lan.gestioncobros.service;

import com.lan.gestioncobros.model.*;
import com.lan.gestioncobros.dto.*;
import com.lan.gestioncobros.repository.*;
import com.lan.gestioncobros.exception.NotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditoriaServiceTest {

    @Mock
    private AuditoriaRepository auditoriaRepository;

    @InjectMocks
    private AuditoriaService auditoriaService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void log_deberiaCrearYGuardarAuditoria() {
        auditoriaService.log("LOGIN", "payload", "admin");

        ArgumentCaptor<Auditoria> captor = ArgumentCaptor.forClass(Auditoria.class);
        verify(auditoriaRepository).save(captor.capture());

        Auditoria audit = captor.getValue();

        assertEquals("LOGIN", audit.getEvento());
        assertEquals("payload", audit.getResumenPayload());
        assertEquals("admin", audit.getUsuarioSistema());
    }

    @Test
    void listarUltimas10_deberiaLlamarAlRepositorio() {
        when(auditoriaRepository.findTop10ByOrderByIdDesc()).thenReturn(List.of());

        auditoriaService.listarUltimas10();

        verify(auditoriaRepository).findTop10ByOrderByIdDesc();
    }
}