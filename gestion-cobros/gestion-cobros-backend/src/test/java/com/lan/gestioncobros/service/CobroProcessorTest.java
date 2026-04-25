package com.lan.gestioncobros.service;

import com.lan.gestioncobros.model.*;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CobroProcessorTest {

    private final CobroProcessor processor = new CobroProcessor();

    @Test
    void procesar_deberiaMarcarComoProcesado_siMontoMenorOIgual1000() {
        Cobro cobro = new Cobro();
        cobro.setMonto(1000.0);

        EstadoCobro resultado = processor.procesar(cobro);

        assertEquals(EstadoCobro.PROCESADO, resultado);
        assertEquals(EstadoCobro.PROCESADO, cobro.getEstado());
        assertNotNull(cobro.getFechaProceso());
    }

    @Test
    void procesar_deberiaMarcarComoFallido_siMontoMayor1000() {
        Cobro cobro = new Cobro();
        cobro.setMonto(1500.0);

        EstadoCobro resultado = processor.procesar(cobro);

        assertEquals(EstadoCobro.FALLIDO, resultado);
        assertEquals(EstadoCobro.FALLIDO, cobro.getEstado());
        assertNotNull(cobro.getFechaProceso());
    }

    @Test
    void procesar_deberiaProcesar_siMontoEsExactamente1000() {
        Cobro cobro = new Cobro();
        cobro.setMonto(1000.0);

        EstadoCobro resultado = processor.procesar(cobro);

        assertEquals(EstadoCobro.PROCESADO, resultado);
    }

    @Test
    void procesar_deberiaAsignarFechaProceso() {
        Cobro cobro = new Cobro();
        cobro.setMonto(500.0);

        LocalDateTime antes = LocalDateTime.now();

        processor.procesar(cobro);

        LocalDateTime despues = LocalDateTime.now();

        assertNotNull(cobro.getFechaProceso());
        assertTrue(!cobro.getFechaProceso().isBefore(antes) &&
                   !cobro.getFechaProceso().isAfter(despues));
    }
}