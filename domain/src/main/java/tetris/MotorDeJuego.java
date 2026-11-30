package tetris;

public class MotorDeJuego {
    private Tablero tablero;
    private Figura figuraActual;
    private EstadoJuego estado;
    private GeneradorFiguras generador;
    private MonitorTablero monitor;
    private String modoActual;

    public MotorDeJuego(GeneradorFiguras generadorInicial) {
        this.generador = generadorInicial;
        this.monitor = new MonitorTablero();
        this.modoActual = "Normal";
        reiniciar();
    }

    public void reiniciar() {
        this.tablero = new Tablero();
        this.estado = new EstadoJuego();
        this.modoActual = "Normal";
        this.figuraActual = generador.siguienteFigura(tablero, estado.getNivel());
    }

    public void procesarAccion(int accion) {
        if (estado.isTerminado()) {
            return;
        }
        switch (accion) {
            case Accion.IZQUIERDA:
                figuraActual.moverIzquierda();
                if (!tablero.figuraCabe(figuraActual)) {
                    figuraActual.moverDerecha();
                }
                break;
            case Accion.DERECHA:
                figuraActual.moverDerecha();
                if (!tablero.figuraCabe(figuraActual)) {
                    figuraActual.moverIzquierda();
                }
                break;
            case Accion.ROTAR:
                figuraActual.rotar();
                if (!tablero.figuraCabe(figuraActual)) {
                    figuraActual.rotarInversa();
                }
                break;
            case Accion.ABAJO:
                avanzarTick();
                break;
            default:
                break;
        }
    }

    public void avanzarTick() {
        if (estado.isTerminado()) {
            return;
        }
        figuraActual.moverAbajo();
        if (!tablero.figuraCabe(figuraActual)) {
            figuraActual.moverArriba();
            tablero.fijarFigura(figuraActual);
            int borradas = tablero.eliminarLineasCompletas();
            estado.registrarLineas(borradas);

            ajustarEstrategia();

            figuraActual = generador.siguienteFigura(tablero, estado.getNivel());
            if (!tablero.figuraCabe(figuraActual)) {
                estado.setTerminado(true);
            }
        }
    }

    private void ajustarEstrategia() {
        int altura = monitor.calcularAlturaMaxima(tablero);
        int huecos = monitor.contarHuecos(tablero);

        if (altura >= 12 || huecos >= 6) {
            if (!"Asistido".equals(modoActual)) {
                setGenerador(new GeneradorGeneroso());
                modoActual = "Asistido";
            }
        } else if (altura <= 4 && huecos == 0 && estado.getNivel() >= 2) {
            if (!"Desafiante".equals(modoActual)) {
                setGenerador(new GeneradorDesafiante());
                modoActual = "Desafiante";
            }
        } else {
            if (!"Normal".equals(modoActual)) {
                setGenerador(new GeneradorBolsa());
                modoActual = "Normal";
            }
        }
    }

    public void setGenerador(GeneradorFiguras nuevoGenerador) {
        this.generador = nuevoGenerador;
    }

    public Tablero getTablero() { return tablero; }
    public Figura getFiguraActual() { return figuraActual; }
    public EstadoJuego getEstado() { return estado; }
    public String getModoActual() { return modoActual; }
}