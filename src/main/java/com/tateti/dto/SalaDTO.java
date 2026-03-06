package com.tateti.dto;

import lombok.Data;

/**
 * DTO para crear o unirse a una sala.
 */
@Data
public class SalaDTO {
    private String codigoSala;   // Si es null al crear, el servidor genera uno
    private String jugadorId;
}
