package tetris;

import java.util.Random;

public class GeneradorDesafiante implements GeneradorFiguras {
    private Random random = new Random();

    @Override
    public Figura siguienteFigura(Tablero tablero, int nivel) {
        int opcion = random.nextInt(3);
        switch (opcion) {
            case 0: return new FiguraS(1, 5);
            case 1: return new FiguraZ(1, 5);
            default: return new FiguraT(1, 5);
        }
    }
}