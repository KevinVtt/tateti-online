package com.tateti.dto;

import lombok.Data;

/**
 * FASE 3 — DTO que el cliente envía para hacer un movimiento.
 */
@Data
public class MovimientoDTO {
    private String codigoSala;
    private int fila;
    private int col;
    private String jugadorId;
}
