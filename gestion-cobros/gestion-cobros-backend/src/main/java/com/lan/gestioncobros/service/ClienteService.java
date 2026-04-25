package com.lan.gestioncobros.service;

import com.lan.gestioncobros.dto.ClienteRequest;
import com.lan.gestioncobros.model.Cliente;
import com.lan.gestioncobros.model.Cobro;
import com.lan.gestioncobros.model.EstadoCobro;
import com.lan.gestioncobros.repository.ClienteRepository;
import com.lan.gestioncobros.repository.CobroRepository;
import com.lan.gestioncobros.exception.NotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final CobroRepository cobroRepository;

    public ClienteService(ClienteRepository clienteRepository, CobroRepository cobroRepository) {
        this.clienteRepository = clienteRepository;
        this.cobroRepository = cobroRepository;
    }

    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }

    public Cliente crearCliente(ClienteRequest clienteRequest) {

        Cliente cliente = new Cliente();
        cliente.setNombre(clienteRequest.getNombre());
        cliente.setCui(clienteRequest.getCui());
        cliente.setEmail(clienteRequest.getEmail());
        cliente.setTelefono(clienteRequest.getTelefono());

        return clienteRepository.save(cliente);
    }

    public List<Cobro> obtenerCobrosFiltrados(
            Long clienteId, 
            EstadoCobro estado, 
            String desde, 
            String hasta
        ) {

        if (!clienteRepository.existsById(clienteId)) {
            throw new NotFoundException("Cliente no existe");
        }

        LocalDateTime fechaDesde = parseFecha(desde);
        LocalDateTime fechaHasta = parseFecha(hasta);

        return cobroRepository.buscarCobros(clienteId, estado, fechaDesde, fechaHasta);
    }

    private LocalDateTime parseFecha(String fecha) {
        if (fecha == null) return null;

        return LocalDateTime.parse(fecha, DateTimeFormatter.ISO_DATE_TIME);
    }
}