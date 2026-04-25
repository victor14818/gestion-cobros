package com.lan.gestioncobros.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public class ProcesarLoteRequest {
    private List<Long> cobroIds;

    public List<Long> getCobroIds() {
        return cobroIds;
    }

    public void setCobroIds(List<Long> cobroIds) {
        this.cobroIds = cobroIds;
    }

}