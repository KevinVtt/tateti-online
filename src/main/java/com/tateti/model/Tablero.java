package com.tateti.model;

/**
 * FASE 2 — Tablero sin Scanner, sin while.
 * Toda la lógica está expuesta como métodos individuales.
 */
public class Tablero {

    private final char[][] celdas;
    private static final int TAMANIO = 3;
    private static final char VACIO = '-';

    public Tablero() {
        celdas = new char[TAMANIO][TAMANIO];
        reiniciar();
    }

    /** Reinicia el tablero a estado vacío */
    public void reiniciar() {
        for (int i = 0; i < TAMANIO; i++)
            for (int j = 0; j < TAMANIO; j++)
                celdas[i][j] = VACIO;
    }

    /**
     * Intenta marcar una celda con el símbolo dado.
     * @return true si el movimiento fue exitoso, false si la celda ya estaba ocupada
     */
    public boolean marcar(int fila, int col, char simbolo) {
        if (fila < 0 || fila >= TAMANIO || col < 0 || col >= TAMANIO) return false;
        if (celdas[fila][col] != VACIO) return false;
        celdas[fila][col] = simbolo;
        return true;
    }

    /**
     * Verifica si el símbolo dado ganó la partida.
     */
    public boolean verificarGanador(char simbolo) {
        // Filas
        for (int i = 0; i < TAMANIO; i++)
            if (celdas[i][0] == simbolo && celdas[i][1] == simbolo && celdas[i][2] == simbolo) return true;

        // Columnas
        for (int j = 0; j < TAMANIO; j++)
            if (celdas[0][j] == simbolo && celdas[1][j] == simbolo && celdas[2][j] == simbolo) return true;

        // Diagonales
        if (celdas[0][0] == simbolo && celdas[1][1] == simbolo && celdas[2][2] == simbolo) return true;
        if (celdas[0][2] == simbolo && celdas[1][1] == simbolo && celdas[2][0] == simbolo) return true;

        return false;
    }

    /**
     * Verifica si el tablero está lleno (empate).
     */
    public boolean estaLleno() {
        for (int i = 0; i < TAMANIO; i++)
            for (int j = 0; j < TAMANIO; j++)
                if (celdas[i][j] == VACIO) return false;
        return true;
    }

    /** Retorna una copia del estado actual del tablero */
    public char[][] getCeldas() {
        char[][] copia = new char[TAMANIO][TAMANIO];
        for (int i = 0; i < TAMANIO; i++)
            copia[i] = celdas[i].clone();
        return copia;
    }

    /** Convierte el tablero a String legible para debug */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < TAMANIO; i++) {
            for (int j = 0; j < TAMANIO; j++) {
                sb.append(celdas[i][j]);
                if (j < TAMANIO - 1) sb.append("|");
            }
            if (i < TAMANIO - 1) sb.append("\n-+-+-\n");
        }
        return sb.toString();
    }
}
