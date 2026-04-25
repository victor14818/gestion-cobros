package com.lan.gestioncobros.dto;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import com.lan.gestioncobros.dto.CustomAuditableRequest;

public class ClienteRequest implements CustomAuditableRequest {

    @NotBlank(message = "El nombre no puede estar vacío")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúñÑ\\s]+$", message = "El nombre solo puede contener letras")
    private String nombre;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "El CUI es obligatorio")
    @Pattern(regexp = "^[0-9]{13}$", message = "El CUI debe tener 13 dígitos")
    private String cui;

    @Column(unique = true, nullable = true)
    @Email(message = "Correo electrónico inválido")
    private String email;

    @Pattern(regexp = "^[0-9]{8}$", message = "El teléfono debe tener 8 dígitos")
    private String telefono;

    public ClienteRequest() {}

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCui() {
        return cui;
    }

    public void setCui(String cui) {
        this.cui = cui;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toAuditSummary() {
        return String.format(
                "nombre=%s, email=%s",
                nombre,
                email
        );
    }
}