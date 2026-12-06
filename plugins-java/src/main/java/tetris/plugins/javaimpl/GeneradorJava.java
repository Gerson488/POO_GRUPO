package tetris.plugins.javaimpl;

import java.util.concurrent.ThreadLocalRandom;

import tetris.*;
import tetris.pluginapi.*;

@PluginInfo(
    id = "generador-java",
    nombre = "Generador Java"
)
public final class GeneradorJava implements GeneradorPlugin, MetadatosPlugin {

    @Override
    public Figura siguienteFigura(Tablero tablero, int nivel) {

        int numero = ThreadLocalRandom.current().nextInt(7);
        int columna = Tablero.COLUMNAS / 2;

        return switch (numero) {
            case 0 -> new FiguraCuadrado(1, columna);
            case 1 -> new FiguraJ(1, columna);
            case 2 -> new FiguraL(1, columna);
            case 3 -> new FiguraLinea(1, columna);
            case 4 -> new FiguraS(1, columna);
            case 5 -> new FiguraT(1, columna);
            default -> new FiguraZ(1, columna);
        };
    }

    @Override
    public String getId() {
        return "generador-java";
    }

    @Override
    public String getNombre() {
        return "Generador Java";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public String getAutor() {
        return "Equipo Tetris";
    }

    @Override
    public String getDescripcion() {
        return "Plugin de referencia implementado en Java.";
    }
}