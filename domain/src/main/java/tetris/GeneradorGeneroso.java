package tetris;

import java.util.Random;

public class GeneradorGeneroso implements GeneradorFiguras {
    private Random random = new Random();

    @Override
    public Figura siguienteFigura(Tablero tablero, int nivel) {
        int opcion = random.nextInt(4);
        switch (opcion) {
            case 0: return new FiguraLinea(1, 5);
            case 1: return new FiguraCuadrado(1, 5);
            case 2: return new FiguraL(1, 5);
            default: return new FiguraJ(1, 5);
        }
    }
}