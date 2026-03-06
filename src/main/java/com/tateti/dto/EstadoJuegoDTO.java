package com.tateti.dto;

import com.tateti.model.Partida;
import lombok.Data;

/**
 * DTO que el servidor envía a los clientes con el estado actualizado del juego.
 */
@Data
public class EstadoJuegoDTO {

    private String codigoSala;
    private char[][] tablero;
    private String estado;          // ESPERANDO, EN_CURSO, TERMINADA
    private String turnoJugadorId;  // quién debe jugar ahora
    private char turnoSimbolo;      // X u O
    private String ganador;         // jugadorId ganador, null si empate o en curso
    private String mensaje;
    private boolean exitoso;

    // Símbolo de cada jugador
    private String jugadorX;
    private String jugadorO;

    public static EstadoJuegoDTO desde(Partida partida, String mensaje, boolean exitoso) {
        EstadoJuegoDTO dto = new EstadoJuegoDTO();
        dto.codigoSala  = partida.getCodigoSala();
        dto.tablero     = partida.getTablero().getCeldas();
        dto.estado      = partida.getEstado();
        dto.ganador     = partida.getGanador();
        dto.mensaje     = mensaje;
        dto.exitoso     = exitoso;

        var jugadores = partida.getJugadores();
        if (!jugadores.isEmpty())  dto.jugadorX = jugadores.get(0);
        if (jugadores.size() > 1)  dto.jugadorO = jugadores.get(1);

        String enTurno = partida.jugadorEnTurno();
        dto.turnoJugadorId = enTurno;
        if (enTurno != null) {
            try { dto.turnoSimbolo = partida.simboloDe(enTurno); }
            catch (Exception ignored) {}
        }

        return dto;
    }

    public static EstadoJuegoDTO error(String mensaje) {
        EstadoJuegoDTO dto = new EstadoJuegoDTO();
        dto.exitoso = false;
        dto.mensaje = mensaje;
        return dto;
    }
}
