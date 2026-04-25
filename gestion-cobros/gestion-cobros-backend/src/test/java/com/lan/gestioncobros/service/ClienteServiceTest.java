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

class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private CobroRepository cobroRepository;

    @InjectMocks
    private ClienteService clienteService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crearCliente_deberiaMapearCorrectamente() {
        ClienteRequest request = new ClienteRequest();
        request.setNombre("Juan");
        request.setCui("1234567890101");
        request.setEmail("juant.test@mail.com");
        request.setTelefono("55555555");

        when(clienteRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Cliente resultado = clienteService.crearCliente(request);

        assertEquals("Juan", resultado.getNombre());
        assertEquals("1234567890101", resultado.getCui());
        assertEquals("juant.test@mail.com", resultado.getEmail());
        assertEquals("55555555", resultado.getTelefono());
    }

    @Test
    void obtenerCobrosFiltrados_deberiaRetornarCobros() {
        Long clienteId = 1L;

        when(clienteRepository.existsById(clienteId)).thenReturn(true);
        when(cobroRepository.buscarCobros(any(), any(), any(), any()))
            .thenReturn(List.of(new Cobro(), new Cobro()));

        List<Cobro> resultado = clienteService.obtenerCobrosFiltrados(
            clienteId,
            EstadoCobro.PENDIENTE,
            "2024-01-01T00:00:00",
            "2024-12-31T00:00:00"
        );

        assertEquals(2, resultado.size());
        verify(cobroRepository).buscarCobros(any(), any(), any(), any());
    }

    @Test
    void obtenerCobrosFiltrados_deberiaLanzarExcepcion_siClienteNoExiste() {
        Long clienteId = 1L;

        when(clienteRepository.existsById(clienteId)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> {
            clienteService.obtenerCobrosFiltrados(clienteId, null, null, null);
        });
    }

    @Test
    void obtenerCobrosFiltrados_deberiaAceptarFechasNull() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(cobroRepository.buscarCobros(any(), any(), any(), any()))
            .thenReturn(List.of());

        clienteService.obtenerCobrosFiltrados(1L, null, null, null);

        verify(cobroRepository).buscarCobros(1L, null, null, null);
    }

}