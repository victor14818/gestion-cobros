package com.lan.gestioncobros.controller;

import com.lan.gestioncobros.dto.ClienteRequest;
import com.lan.gestioncobros.model.Cliente;
import com.lan.gestioncobros.model.Cobro;
import com.lan.gestioncobros.model.EstadoCobro;
import com.lan.gestioncobros.service.ClienteService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public ResponseEntity<List<Cliente>> listarClientes() {
        return ResponseEntity.ok(clienteService.listarClientes());
    }

    @PostMapping
    public ResponseEntity<Cliente> crearCliente(
        @Valid @RequestBody ClienteRequest clienteRequest, 
        HttpServletRequest request) {
        
        // Auditoria
        request.setAttribute("AUDIT_BODY", clienteRequest);

        Cliente nuevoCliente = clienteService.crearCliente(clienteRequest);

        return ResponseEntity
                .status(201)
                .body(nuevoCliente);
    }

    @GetMapping("/{id}/cobros")
    public ResponseEntity<List<Cobro>> obtenerCobrosCliente(
            @PathVariable Long id,
            @RequestParam(required = false) EstadoCobro estado,
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta
    ) {

        List<Cobro> cobros = clienteService.obtenerCobrosFiltrados(
                id, estado, desde, hasta
        );

        return ResponseEntity.ok(cobros);
    }

}