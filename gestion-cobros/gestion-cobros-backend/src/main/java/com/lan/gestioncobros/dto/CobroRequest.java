package com.lan.gestioncobros.dto;

import com.lan.gestioncobros.dto.CustomAuditableRequest;

import jakarta.validation.constraints.*;

public class CobroRequest implements CustomAuditableRequest {

    @NotNull(message = "clienteId es obligatorio")
    private Long clienteId;

    @NotNull(message = "monto es obligatorio")
    @Positive
    private Double monto;

    @NotBlank(message = "moneda es obligatoria")
    @Pattern(regexp = "^[A-Z]{3}$", message = "moneda debe ser código ISO de 3 letras (ej: GTQ, USD)")
    private String moneda;

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    @Override
    public String toAuditSummary() {
        return String.format(
                "clienteId=%s, monto=%s, moneda=%s",
                clienteId,
                monto,
                moneda
        );
    }
}