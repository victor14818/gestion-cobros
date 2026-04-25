package com.lan.gestioncobros.service;

import com.lan.gestioncobros.model.Cliente;
import com.lan.gestioncobros.model.Cobro;
import com.lan.gestioncobros.model.EstadoCobro;
import com.lan.gestioncobros.dto.CobroRequest;
import com.lan.gestioncobros.dto.ProcesarLoteResponse;
import com.lan.gestioncobros.repository.CobroRepository;
import com.lan.gestioncobros.repository.ClienteRepository;
import com.lan.gestioncobros.exception.NotFoundException;
import com.lan.gestioncobros.exception.BusinessException;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import java.time.LocalDateTime;

@Service
public class CobroService {

    private final CobroRepository cobroRepository;
    private final ClienteRepository clienteRepository;
    private final CobroAsyncService cobroAsyncService;
    private final CobroProcessor cobroProcessor;

    public CobroService(CobroRepository cobroRepository,
                        ClienteRepository clienteRepository,
                        CobroAsyncService cobroAsyncService,
                        CobroProcessor cobroProcessor) {
        this.cobroRepository = cobroRepository;
        this.clienteRepository = clienteRepository;
        this.cobroAsyncService = cobroAsyncService;
        this.cobroProcessor = cobroProcessor;
    }

    public List<Cobro> listarCobros() {
        return cobroRepository.findAll();
    }

    public Cobro registrarCobro(CobroRequest request) {

        if (request.getMonto() == null || request.getMonto() <= 0) {
            throw new BusinessException("El monto debe ser mayor que 0");
        }

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new NotFoundException("El cliente no existe"));

        Cobro cobro = new Cobro();
        cobro.setCliente(cliente);
        cobro.setMonto(request.getMonto());
        cobro.setMoneda(request.getMoneda());
        cobro.setEstado(EstadoCobro.PENDIENTE);
        cobro.setFechaCreacion(LocalDateTime.now());

        return cobroRepository.save(cobro);
    }

    public Cobro procesarCobro(Long id) {

        Cobro cobro = cobroRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cobro no existe"));

        if (cobro.getEstado() != EstadoCobro.PENDIENTE) {
            throw new IllegalStateException("El cobro ya fue procesado");
        }

        cobroProcessor.procesar(cobro);

        return cobroRepository.save(cobro);
    }

    public ProcesarLoteResponse procesarLote(List<Long> ids) {

        List<CompletableFuture<EstadoCobro>> futures = ids.stream()
                .map(cobroAsyncService::procesarCobroAsync)
                .toList();

        // // Esperar que todos los futuros terminen
        // try {
        //     CompletableFuture.allOf(
        //         futures.toArray(new CompletableFuture[0])
        //     ).join();
        // } catch (Exception e) { 
        //     // Se ignora ya que se maneja por cada future  
        // }
    
        int procesados = 0;
        int fallidos = 0;

        for (CompletableFuture<EstadoCobro> future : futures) {
            try {
                EstadoCobro estado = future.join();

                if (estado == EstadoCobro.PROCESADO) {
                    procesados++;
                } else {
                    fallidos++;
                }
            } catch (Exception e) {
                fallidos++;
            }
        }

        return new ProcesarLoteResponse(ids.size(), procesados, fallidos);
    }

}