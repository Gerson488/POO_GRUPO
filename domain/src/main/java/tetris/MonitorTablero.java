package tetris;

public class MonitorTablero {

    public int calcularAlturaMaxima(Tablero tablero) {
        for (int fila = 0; fila < Tablero.FILAS; fila++) {
            for (int col = 0; col < Tablero.COLUMNAS; col++) {
                if (tablero.getCelda(fila, col) == 1) {
                    return Tablero.FILAS - fila;
                }
            }
        }
        return 0;
    }

    public int contarHuecos(Tablero tablero) {
        int huecos = 0;
        for (int col = 0; col < Tablero.COLUMNAS; col++) {
            boolean encontroBloque = false;
            for (int fila = 0; fila < Tablero.FILAS; fila++) {
                if (tablero.getCelda(fila, col) == 1) {
                    encontroBloque = true;
                } else if (encontroBloque) {
                    huecos++;
                }
            }
        }
        return huecos;
    }
}