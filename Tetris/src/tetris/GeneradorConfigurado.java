package tetris;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GeneradorConfigurado implements GeneradorFiguras {
    private final ConfiguracionNivel config;
    private final List<String> bolsa = new ArrayList<>();
    private String ultimaFigura = null;

    public GeneradorConfigurado(ConfiguracionNivel config) {
        this.config = (config != null) ? config : new ConfiguracionNivel();
    }

    private void rellenarBolsa() {
        bolsa.clear();
        bolsa.addAll(config.getFigurasSeleccionadas());
        Collections.shuffle(bolsa);
        if (bolsa.size() > 1 && bolsa.get(0).equals(ultimaFigura)) {
            String primera = bolsa.remove(0);
            bolsa.add(primera);
        }
    }

    private Figura crearFiguraBase(String tipo) {
        switch (tipo) {
            case "LINEA": return new FiguraLinea(1, 5);
            case "CUADRADO": return new FiguraCuadrado(1, 5);
            case "T": return new FiguraT(1, 5);
            case "S": return new FiguraS(1, 5);
            case "Z": return new FiguraZ(1, 5);
            case "J": return new FiguraJ(1, 5);
            case "L":
            default: return new FiguraL(1, 5);
        }
    }

    @Override
    public Figura siguienteFigura(Tablero tablero, int nivel) {
        if (bolsa.isEmpty()) {
            rellenarBolsa();
        }
        String tipo = bolsa.remove(0);
        ultimaFigura = tipo;

        Figura base = crearFiguraBase(tipo);
        if ("ORIGINAL".equalsIgnoreCase(config.getColorSeleccionado())) {
            return base;
        }
        return new FiguraConColor(base, config.getColorSeleccionado());
    }

    private static class FiguraConColor extends Figura {
        private final Figura base;

        public FiguraConColor(Figura base, String nuevoColor) {
            super(base.getFila(), base.getColumna(), nuevoColor);
            this.base = base;
        }

        @Override
        public List<Celda> obtenerForma() {
            return base.obtenerForma();
        }

        @Override
        public void rotar() {
            super.rotar();
            base.rotar();
        }

        @Override
        public void rotarInversa() {
            super.rotarInversa();
            base.rotarInversa();
        }

        @Override
        public void moverIzquierda() {
            super.moverIzquierda();
            base.moverIzquierda();
        }

        @Override
        public void moverDerecha() {
            super.moverDerecha();
            base.moverDerecha();
        }

        @Override
        public void moverAbajo() {
            super.moverAbajo();
            base.moverAbajo();
        }

        @Override
        public void moverArriba() {
            super.moverArriba();
            base.moverArriba();
        }
    }
}