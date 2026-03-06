package com.tateti.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * FASE 2 — Partida: maneja turno, jugadores y estado.
 */
@Getter
public class Partida {

    private final String codigoSala;
    private final Tablero tablero;
    private final List<String> jugadores;   // jugadores[0] = X, jugadores[1] = O
    private int turnoActual;                // 0 → jugador X, 1 → jugador O
    private boolean terminada;
    private String ganador;                 // null = empate o en curso
    private String estado;                  // "ESPERANDO", "EN_CURSO", "TERMINADA"

    public Partida(String codigoSala) {
        this.codigoSala = codigoSala;
        this.tablero = new Tablero();
        this.jugadores = new ArrayList<>();
        this.turnoActual = 0;
        this.terminada = false;
        this.ganador = null;
        this.estado = "ESPERANDO";
    }

    // ─── Gestión de jugadores ─────────────────────────────

    public boolean agregarJugador(String jugadorId) {
        if (jugadores.size() >= 2 || jugadores.contains(jugadorId)) return false;
        jugadores.add(jugadorId);
        if (jugadores.size() == 2) estado = "EN_CURSO";
        return true;
    }

    public boolean tieneJugador(String jugadorId) {
        return jugadores.contains(jugadorId);
    }

    public boolean estaLlena() {
        return jugadores.size() >= 2;
    }

    // ─── Símbolo del jugador ──────────────────────────────

    public char simboloDe(String jugadorId) {
        int idx = jugadores.indexOf(jugadorId);
        if (idx == 0) return 'X';
        if (idx == 1) return 'O';
        throw new IllegalArgumentException("Jugador no encontrado en esta sala");
    }

    public String jugadorEnTurno() {
        if (jugadores.size() <= turnoActual) return null;
        return jugadores.get(turnoActual);
    }

    // ─── Movimiento ──────────────────────────────────────

    /**
     * FASE 2 — hacerMovimiento: valida turno, marca, verifica ganador y cambia turno.
     * @return resultado del movimiento
     */
    public ResultadoMovimiento hacerMovimiento(String jugadorId, int fila, int col) {
        if (terminada) {
            return new ResultadoMovimiento(false, "La partida ya terminó", this);
        }
        if (!"EN_CURSO".equals(estado)) {
            return new ResultadoMovimiento(false, "La partida aún no comenzó", this);
        }
        if (!jugadorId.equals(jugadorEnTurno())) {
            return new ResultadoMovimiento(false, "No es tu turno", this);
        }

        char simbolo = simboloDe(jugadorId);

        boolean marcado = tablero.marcar(fila, col, simbolo);
        if (!marcado) {
            return new ResultadoMovimiento(false, "Celda ocupada o fuera de rango", this);
        }

        // ¿Ganó?
        if (tablero.verificarGanador(simbolo)) {
            terminada = true;
            ganador = jugadorId;
            estado = "TERMINADA";
            return new ResultadoMovimiento(true, "¡" + simbolo + " ganó!", this);
        }

        // ¿Empate?
        if (tablero.estaLleno()) {
            terminada = true;
            ganador = null;
            estado = "TERMINADA";
            return new ResultadoMovimiento(true, "¡Empate!", this);
        }

        // Cambiar turno
        turnoActual = (turnoActual + 1) % 2;
        return new ResultadoMovimiento(true, "Movimiento realizado", this);
    }

    // ─── Inner class resultado ────────────────────────────

    public record ResultadoMovimiento(boolean exitoso, String mensaje, Partida partida) {}
}
