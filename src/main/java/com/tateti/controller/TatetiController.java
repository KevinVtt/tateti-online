package com.tateti.controller;

import com.tateti.dto.EstadoJuegoDTO;
import com.tateti.dto.MovimientoDTO;
import com.tateti.dto.SalaDTO;
import com.tateti.model.Partida;
import com.tateti.service.SalaService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * FASE 3 & 4 — Controlador WebSocket que maneja:
 *  - /app/crear  → crear sala
 *  - /app/unirse → unirse a sala existente
 *  - /app/mover  → hacer un movimiento
 *
 * Responde a /topic/sala/{codigoSala} para que ambos clientes actualicen la UI.
 */
@Controller
@RequiredArgsConstructor
public class TatetiController {

    private final SalaService salaService;
    private final SimpMessagingTemplate messagingTemplate;

    // ─── Crear sala ───────────────────────────────────────

    /**
     * Cliente envía: { jugadorId: "..." }
     * Servidor responde en /topic/sala/{codigo} con el estado inicial.
     */
    @MessageMapping("/crear")
    public void crearSala(SalaDTO dto) {
        if (dto.getJugadorId() == null || dto.getJugadorId().isBlank()) {
            // No podemos responder sin destino, ignoramos
            return;
        }

        Partida partida = salaService.crearSala(dto.getJugadorId());
        EstadoJuegoDTO estado = EstadoJuegoDTO.desde(partida,
            "Sala " + partida.getCodigoSala() + " creada. Esperando oponente...", true);

        // Notificamos al creador por su canal personal (aún no conoce el código de sala)
        messagingTemplate.convertAndSend("/topic/init/" + dto.getJugadorId(), estado);
        // También broadcast al canal de sala (por si ya estuviera suscripto)
        broadcast(partida.getCodigoSala(), estado);
    }

    // ─── Unirse a sala ────────────────────────────────────

    /**
     * Cliente envía: { codigoSala: "ABC123", jugadorId: "..." }
     * Servidor responde en /topic/sala/{codigo} notificando a ambos jugadores.
     */
    @MessageMapping("/unirse")
    public void unirseASala(SalaDTO dto) {
        if (dto.getCodigoSala() == null || dto.getJugadorId() == null) return;

        Partida partida = salaService.unirseASala(dto.getCodigoSala(), dto.getJugadorId());

        if (partida == null) {
            // Informamos solo al jugador que intentó unirse (si usáramos sesiones)
            // Como simplificación, enviamos al topic con el código que intentó usar
            EstadoJuegoDTO error = EstadoJuegoDTO.error("Sala no encontrada o llena");
            error.setCodigoSala(dto.getCodigoSala());
            broadcast(dto.getCodigoSala(), error);
            return;
        }

        String msg = partida.estaLlena()
            ? "¡Comienza el juego! Turno de X"
            : "Te uniste a la sala. Esperando oponente...";

        EstadoJuegoDTO estado = EstadoJuegoDTO.desde(partida, msg, true);
        broadcast(partida.getCodigoSala(), estado);
    }

    // ─── Movimiento ───────────────────────────────────────

    /**
     * FASE 3 — Recibe movimiento, valida, actualiza tablero y broadcast.
     * Cliente envía: { codigoSala: "...", fila: 0, col: 1, jugadorId: "..." }
     */
    @MessageMapping("/mover")
    public void hacerMovimiento(MovimientoDTO dto) {
        Partida partida = salaService.obtenerSala(dto.getCodigoSala());

        if (partida == null) {
            EstadoJuegoDTO error = EstadoJuegoDTO.error("Sala no encontrada");
            broadcast(dto.getCodigoSala(), error);
            return;
        }

        Partida.ResultadoMovimiento resultado = partida.hacerMovimiento(
            dto.getJugadorId(), dto.getFila(), dto.getCol()
        );

        EstadoJuegoDTO estado = EstadoJuegoDTO.desde(partida, resultado.mensaje(), resultado.exitoso());
        broadcast(partida.getCodigoSala(), estado);
    }

    // ─── Helper broadcast ─────────────────────────────────

    private void broadcast(String codigoSala, EstadoJuegoDTO estado) {
        messagingTemplate.convertAndSend("/topic/sala/" + codigoSala, estado);
    }
}
