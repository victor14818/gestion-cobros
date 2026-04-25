package com.lan.gestioncobros.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String evento;

    @Column(name = "resumen_payload", length = 1000)
    private String resumenPayload;

    private OffsetDateTime fecha;

    @Column(name = "usuario_sistema")
    private String usuarioSistema;

    public Auditoria() {}

    public Auditoria(String evento, String resumenPayload, String usuarioSistema) {
        this.evento = evento;
        this.resumenPayload = resumenPayload;
        this.usuarioSistema = usuarioSistema;
        this.fecha = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public String getResumenPayload() {
        return resumenPayload;
    }

    public void setResumenPayload(String resumenPayload) {
        this.resumenPayload = resumenPayload;
    }

    public OffsetDateTime fecha() {
        return fecha;
    }

    public void setFechaCreacion(OffsetDateTime fecha) {
        this.fecha = fecha;
    }

    public String getUsuarioSistema() {
        return usuarioSistema;
    }

    public void setUsuarioSistema(String usuarioSistema) {
        this.usuarioSistema = usuarioSistema;
    }

}