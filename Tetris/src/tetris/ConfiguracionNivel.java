package tetris;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ConfiguracionNivel {
    public static final List<String> TODAS_LAS_FIGURAS = Arrays.asList(
            "LINEA", "CUADRADO", "T", "S", "Z", "J", "L"
    );

    public static final List<String> COLORES_DISPONIBLES = Arrays.asList(
            "ORIGINAL", "CELESTE", "AMARILLO", "MORADO", "VERDE", "ROJO", "AZUL", "NARANJA"
    );

    private final List<String> figurasSeleccionadas;
    private final String colorSeleccionado;
    private final boolean personalizado;

    public ConfiguracionNivel() {
        this.figurasSeleccionadas = new ArrayList<>(TODAS_LAS_FIGURAS);
        this.colorSeleccionado = "ORIGINAL";
        this.personalizado = false;
    }

    public ConfiguracionNivel(List<String> figurasSeleccionadas, String colorSeleccionado, boolean personalizado) {
        if (figurasSeleccionadas == null || figurasSeleccionadas.isEmpty()) {
            this.figurasSeleccionadas = new ArrayList<>(TODAS_LAS_FIGURAS);
        } else {
            this.figurasSeleccionadas = new ArrayList<>(figurasSeleccionadas);
        }
        this.colorSeleccionado = (colorSeleccionado == null || colorSeleccionado.trim().isEmpty())
                ? "ORIGINAL"
                : colorSeleccionado;
        this.personalizado = personalizado;
    }

    public List<String> getFigurasSeleccionadas() {
        return figurasSeleccionadas;
    }

    public String getColorSeleccionado() {
        return colorSeleccionado;
    }

    public boolean isPersonalizado() {
        return personalizado;
    }
}
