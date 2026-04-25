package com.lan.gestioncobros.controller;

import com.lan.gestioncobros.model.Cobro;
import com.lan.gestioncobros.dto.CobroRequest;
import com.lan.gestioncobros.dto.ProcesarLoteRequest;
import com.lan.gestioncobros.dto.ProcesarLoteResponse;
import com.lan.gestioncobros.service.CobroService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/cobros")
public class CobroController {

    private final CobroService cobroService;

    public CobroController(CobroService cobroService) {
        this.cobroService = cobroService;
    }

    @GetMapping
    public ResponseEntity<List<Cobro>> listarCobros() {
        return ResponseEntity.ok(cobroService.listarCobros());
    }

    @PostMapping
    public ResponseEntity<Cobro> registrarCobro(
        @Valid @RequestBody CobroRequest cobroRequest,
        HttpServletRequest request) {

        // Auditoria
        request.setAttribute("AUDIT_BODY", cobroRequest);

        Cobro nuevoCobro = cobroService.registrarCobro(cobroRequest);

        return ResponseEntity
                .status(201)
                .body(nuevoCobro);
    }

    @PostMapping("/{id}/procesar")
    public ResponseEntity<Cobro> procesarCobro(@PathVariable Long id) {

        Cobro cobroProcesado = cobroService.procesarCobro(id);

        return ResponseEntity.ok(cobroProcesado);
    }

    @PostMapping("/lotes/procesar")
    public ResponseEntity<ProcesarLoteResponse> procesarLote(@RequestBody ProcesarLoteRequest request) {

        ProcesarLoteResponse response = 
                cobroService.procesarLote(request.getCobroIds());

        return ResponseEntity.ok(response);
    }

}