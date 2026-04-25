package com.lan.gestioncobros.service;

import org.springframework.stereotype.Service;
import com.lan.gestioncobros.model.Auditoria;
import com.lan.gestioncobros.repository.AuditoriaRepository;

import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    public void log(String evento, String resumenPayload, String usuarioSistema) {
        Auditoria audit = new Auditoria(evento, resumenPayload, usuarioSistema);
        auditoriaRepository.save(audit);
    }

    public List<Auditoria> listarUltimas10() {
        return auditoriaRepository.findTop10ByOrderByIdDesc();
    }

}