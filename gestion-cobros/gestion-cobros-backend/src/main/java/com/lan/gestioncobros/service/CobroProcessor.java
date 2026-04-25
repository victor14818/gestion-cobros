package com.lan.gestioncobros.service;

import com.lan.gestioncobros.model.Cobro;
import com.lan.gestioncobros.model.EstadoCobro;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CobroProcessor {

    public EstadoCobro procesar(Cobro cobro) {

        EstadoCobro estado;

        if (cobro.getMonto() <= 1000) {
            estado = EstadoCobro.PROCESADO;
        } else {
            estado = EstadoCobro.FALLIDO;
        }

        cobro.setEstado(estado);
        cobro.setFechaProceso(LocalDateTime.now());

        return estado;
    }
}