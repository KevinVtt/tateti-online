package com.tateti.service;

import com.tateti.model.Partida;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * FASE 4 — Gestión de salas en memoria con ConcurrentHashMap.
 */
@Service
public class SalaService {

    // Mapa de codigoSala → Partida
    private final Map<String, Partida> salas = new ConcurrentHashMap<>();

    // ─── Crear sala ───────────────────────────────────────

    /**
     * Crea una nueva sala con un código aleatorio y agrega al jugador como Jugador X.
     */
    public Partida crearSala(String jugadorId) {
        String codigo = generarCodigo();
        Partida partida = new Partida(codigo);
        partida.agregarJugador(jugadorId);
        salas.put(codigo, partida);
        return partida;
    }

    // ─── Unirse a sala ────────────────────────────────────

    /**
     * Intenta que un jugador se una a la sala indicada.
     * @return la Partida si pudo unirse, null si la sala no existe o está llena
     */
    public Partida unirseASala(String codigoSala, String jugadorId) {
        Partida partida = salas.get(codigoSala);
        if (partida == null) return null;
        if (partida.estaLlena() && !partida.tieneJugador(jugadorId)) return null;
        partida.agregarJugador(jugadorId);
        return partida;
    }

    // ─── Buscar sala ──────────────────────────────────────

    public Partida obtenerSala(String codigoSala) {
        return salas.get(codigoSala);
    }

    public boolean existeSala(String codigoSala) {
        return salas.containsKey(codigoSala);
    }

    // ─── Utilidad ─────────────────────────────────────────

    private String generarCodigo() {
        // Código corto de 6 caracteres alfanuméricos en mayúsculas
        return UUID.randomUUID().toString()
                   .replace("-", "")
                   .substring(0, 6)
                   .toUpperCase();
    }
}
