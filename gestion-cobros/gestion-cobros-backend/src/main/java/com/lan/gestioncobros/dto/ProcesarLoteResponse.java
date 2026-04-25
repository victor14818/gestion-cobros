package com.lan.gestioncobros.dto;

public class ProcesarLoteResponse {

    private int total;
    private int procesados;
    private int fallidos;

    public ProcesarLoteResponse(int total, int procesados, int fallidos) {
        this.total = total;
        this.procesados = procesados;
        this.fallidos = fallidos;
    }

    public int getTotal() {
        return total;
    }

    public int getProcesados() {
        return procesados;
    }

    public int getFallidos() {
        return fallidos;
    }
}