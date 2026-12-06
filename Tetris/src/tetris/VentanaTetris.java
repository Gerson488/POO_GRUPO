package tetris;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class VentanaTetris extends JPanel {
    private static final int TAM = 30;
    private static final int ANCHO_PANEL = 180;
    private final MotorDeJuego motor;
    private final ConfiguracionNivel config;
    private final ControlAudioTetris controlAudio = new ControlAudioTetris();
    private final EstadisticasTetris estadisticas = new EstadisticasTetris();

    private final Timer timerCaida;
    private Timer timerGameOver;
    private int filaLlenadoGameOver = -1;
    private boolean animacionGameOverActiva = false;
    private boolean dialogoGameOverMostrado = false;
    private boolean partidaRegistrada = false;

    private Figura ultimaFiguraActiva;
    private int ultimaFilaFigura = Integer.MIN_VALUE;
    private int ultimaColumnaFigura = Integer.MIN_VALUE;
    private int ultimaRotacionFigura = Integer.MIN_VALUE;
    private int ultimasLineas = 0;

    public VentanaTetris() {
        this(new ConfiguracionNivel());
    }

    public VentanaTetris(ConfiguracionNivel config) {
        this.config = (config != null) ? config : new ConfiguracionNivel();
        this.motor = new MotorDeJuego(this.config);

        int anchoTablero = Tablero.COLUMNAS * TAM;
        int altoTablero = Tablero.FILAS * TAM;
        setPreferredSize(new Dimension(anchoTablero + ANCHO_PANEL, altoTablero));
        setBackground(new Color(18, 18, 22));
        setFocusable(true);

        solicitarNombreJugador();
        sincronizarReferenciaPieza();
        ultimasLineas = motor.getEstado().getLineas();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                teclaPresionada(e.getKeyCode());
            }
        });

        timerCaida = new Timer(500, e -> {
            if (!motor.getEstado().isTerminado()) {
                motor.avanzarTick();
                evaluarEventosSonido();
                if (motor.getEstado().isTerminado()) {
                    iniciarSecuenciaGameOver();
                }
                repaint();
            }
        });
        timerCaida.start();
        controlAudio.iniciarMusicaJuego();
    }

    private void solicitarNombreJugador() {
        String nombre = JOptionPane.showInputDialog(
                this,
                "Ingresa tu nombre para la partida:",
                "Jugador",
                JOptionPane.PLAIN_MESSAGE
        );
        estadisticas.setJugadorActual(nombre);
    }

    private String construirResumenEstadisticas() {
        EstadoJuego estado = motor.getEstado();
        StringBuilder sb = new StringBuilder();
        sb.append("Jugador: ").append(estadisticas.getJugadorActual()).append("\n");
        sb.append("Puntos: ").append(estado.getPuntos()).append("\n");
        sb.append("Nivel: ").append(estado.getNivel()).append("\n");
        sb.append("Lineas: ").append(estado.getLineas()).append("\n\n");
        sb.append("TOP PUNTAJES:\n");

        List<EstadisticasTetris.Registro> top = estadisticas.getTopRegistros();
        int limite = Math.min(5, top.size());
        if (limite == 0) {
            sb.append("Sin registros aun.");
        } else {
            for (int i = 0; i < limite; i++) {
                EstadisticasTetris.Registro r = top.get(i);
                sb.append(i + 1).append(". ").append(r.nombre)
                        .append(" - ").append(r.puntos)
                        .append(" pts (Nv ").append(r.nivel).append(")\n");
            }
        }
        return sb.toString();
    }

    private void sincronizarReferenciaPieza() {
        Figura actual = motor.getFiguraActual();
        ultimaFiguraActiva = actual;
        if (actual != null) {
            ultimaFilaFigura = actual.getFila();
            ultimaColumnaFigura = actual.getColumna();
            ultimaRotacionFigura = actual.getRotacion();
        } else {
            ultimaFilaFigura = Integer.MIN_VALUE;
            ultimaColumnaFigura = Integer.MIN_VALUE;
            ultimaRotacionFigura = Integer.MIN_VALUE;
        }
    }

    private void evaluarEventosSonido() {
        int lineasActuales = motor.getEstado().getLineas();
        int lineasEliminadas = lineasActuales - ultimasLineas;
        if (lineasEliminadas > 0) {
            controlAudio.sonarLineasEliminadas(lineasEliminadas);
        }
        ultimasLineas = lineasActuales;

        Figura actual = motor.getFiguraActual();
        if (ultimaFiguraActiva != null && actual != ultimaFiguraActiva) {
            controlAudio.sonarPosicionar();
            sincronizarReferenciaPieza();
            return;
        }

        if (actual != null) {
            if (actual.getFila() != ultimaFilaFigura
                    || actual.getColumna() != ultimaColumnaFigura
                    || actual.getRotacion() != ultimaRotacionFigura) {
                if (actual.getColumna() != ultimaColumnaFigura || actual.getRotacion() != ultimaRotacionFigura) {
                    controlAudio.sonarMover();
                }
                sincronizarReferenciaPieza();
            }
        } else {
            sincronizarReferenciaPieza();
        }
    }

    private void iniciarSecuenciaGameOver() {
        if (animacionGameOverActiva || dialogoGameOverMostrado) {
            return;
        }
        if (!partidaRegistrada) {
            EstadoJuego estado = motor.getEstado();
            estadisticas.registrarPartida(estado.getPuntos(), estado.getNivel(), estado.getLineas());
            partidaRegistrada = true;
        }
        controlAudio.sonarGameOver();
        animacionGameOverActiva = true;
        filaLlenadoGameOver = Tablero.FILAS - 1;

        timerGameOver = new Timer(45, e -> {
            repaint();
            filaLlenadoGameOver--;
            if (filaLlenadoGameOver < 0) {
                timerGameOver.stop();
                animacionGameOverActiva = false;
                mostrarDialogoReiniciar();
            }
        });
        timerGameOver.start();
    }

    private void mostrarDialogoReiniciar() {
        if (dialogoGameOverMostrado) {
            return;
        }
        dialogoGameOverMostrado = true;

        SwingUtilities.invokeLater(() -> {
            JFrame marcoActual = (JFrame) SwingUtilities.getWindowAncestor(this);
            String mensaje = "GAME OVER\n\n" + construirResumenEstadisticas() + "\n¿Reiniciar partida?";
            String[] opciones = {"Sí", "No"};
            int seleccion = JOptionPane.showOptionDialog(
                    marcoActual,
                    mensaje,
                    "GAME OVER",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );

            if (seleccion == 0) {
                reiniciarPartidaCompleta();
            } else {
                controlAudio.detenerMusica();
                if (marcoActual != null) {
                    marcoActual.dispose();
                }
                new MenuEntrada().setVisible(true);
            }
        });
    }

    private void reiniciarPartidaCompleta() {
        if (timerGameOver != null && timerGameOver.isRunning()) {
            timerGameOver.stop();
        }
        filaLlenadoGameOver = -1;
        animacionGameOverActiva = false;
        dialogoGameOverMostrado = false;
        partidaRegistrada = false;
        motor.reiniciar();
        solicitarNombreJugador();
        ultimasLineas = motor.getEstado().getLineas();
        sincronizarReferenciaPieza();
        controlAudio.iniciarMusicaJuego();
        repaint();
        requestFocusInWindow();
    }

    private void teclaPresionada(int tecla) {
        if (tecla == KeyEvent.VK_MINUS || tecla == KeyEvent.VK_SUBTRACT) {
            controlAudio.bajarVolumen();
            repaint();
            return;
        }
        if (tecla == KeyEvent.VK_PLUS || tecla == KeyEvent.VK_ADD || tecla == KeyEvent.VK_EQUALS) {
            controlAudio.subirVolumen();
            repaint();
            return;
        }
        if (tecla == KeyEvent.VK_M) {
            controlAudio.alternarSilencio();
            repaint();
            return;
        }

        if (motor.getEstado().isTerminado() || animacionGameOverActiva) {
            return;
        }

        switch (tecla) {
            case KeyEvent.VK_LEFT:
                motor.procesarAccion(Accion.IZQUIERDA);
                evaluarEventosSonido();
                break;
            case KeyEvent.VK_RIGHT:
                motor.procesarAccion(Accion.DERECHA);
                evaluarEventosSonido();
                break;
            case KeyEvent.VK_UP:
                motor.procesarAccion(Accion.ROTAR);
                evaluarEventosSonido();
                break;
            case KeyEvent.VK_DOWN:
                motor.procesarAccion(Accion.ABAJO);
                evaluarEventosSonido();
                if (motor.getEstado().isTerminado()) {
                    iniciarSecuenciaGameOver();
                }
                break;
            default:
                break;
        }
        repaint();
    }

    private Figura obtenerFiguraSiguienteMuestra() {
        return motor.getSiguienteFigura();
    }

    private Figura crearCopiaLimpia(Figura origen) {
        if (origen == null) {
            return null;
        }
        switch (origen.getClass().getSimpleName()) {
            case "FiguraLinea":
                return new FiguraLinea(0, 0);
            case "FiguraCuadrado":
                return new FiguraCuadrado(0, 0);
            case "FiguraT":
                return new FiguraT(0, 0);
            case "FiguraL":
                return new FiguraL(0, 0);
            case "FiguraJ":
                return new FiguraJ(0, 0);
            case "FiguraS":
                return new FiguraS(0, 0);
            case "FiguraZ":
                return new FiguraZ(0, 0);
            default:
                return origen;
        }
    }

    private void dibujarMuestraFigura(Graphics g, Figura figuraMuestra, int xCaja, int yCaja, int wCaja, int hCaja) {
        g.setColor(new Color(28, 18, 26));
        g.fillRect(xCaja, yCaja, wCaja, hCaja);
        g.setColor(new Color(120, 110, 125));
        g.drawRect(xCaja, yCaja, wCaja, hCaja);

        if (figuraMuestra == null) {
            return;
        }

        List<Celda> celdas = figuraMuestra.celdasEnTablero();
        if (celdas == null || celdas.isEmpty()) {
            return;
        }

        int minFila = Integer.MAX_VALUE;
        int maxFila = Integer.MIN_VALUE;
        int minCol = Integer.MAX_VALUE;
        int maxCol = Integer.MIN_VALUE;

        for (Celda c : celdas) {
            if (c.getFila() < minFila) minFila = c.getFila();
            if (c.getFila() > maxFila) maxFila = c.getFila();
            if (c.getColumna() < minCol) minCol = c.getColumna();
            if (c.getColumna() > maxCol) maxCol = c.getColumna();
        }

        int anchoCeldas = maxCol - minCol + 1;
        int altoCeldas = maxFila - minFila + 1;
        int tamCeldaMuestra = 18;

        int totalAnchoPx = anchoCeldas * tamCeldaMuestra;
        int totalAltoPx = altoCeldas * tamCeldaMuestra;

        int inicioX = xCaja + (wCaja - totalAnchoPx) / 2;
        int inicioY = yCaja + (hCaja - totalAltoPx) / 2;

        Color colorFigura = traducirColor(figuraMuestra.getColor());
        for (Celda c : celdas) {
            int dx = inicioX + (c.getColumna() - minCol) * tamCeldaMuestra;
            int dy = inicioY + (c.getFila() - minFila) * tamCeldaMuestra;

            g.setColor(colorFigura);
            g.fillRect(dx + 1, dy + 1, tamCeldaMuestra - 2, tamCeldaMuestra - 2);
            g.setColor(colorFigura.darker());
            g.drawRect(dx + 1, dy + 1, tamCeldaMuestra - 3, tamCeldaMuestra - 3);
        }
    }

    private Color traducirColor(String nombre) {
        if (nombre == null) return Color.WHITE;
        switch (nombre) {
            case "CELESTE": return Color.CYAN;
            case "AMARILLO": return Color.YELLOW;
            case "MORADO": return new Color(150, 0, 200);
            case "VERDE": return Color.GREEN;
            case "ROJO": return Color.RED;
            case "AZUL": return Color.BLUE;
            case "NARANJA": return Color.ORANGE;
            default: return Color.WHITE;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int anchoTablero = Tablero.COLUMNAS * TAM;
        int altoTablero = Tablero.FILAS * TAM;

        // Fondo del tablero
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, anchoTablero, altoTablero);

        // Cuadrícula del tablero
        g.setColor(new Color(32, 32, 40));
        for (int f = 0; f <= Tablero.FILAS; f++) {
            g.drawLine(0, f * TAM, anchoTablero, f * TAM);
        }
        for (int c = 0; c <= Tablero.COLUMNAS; c++) {
            g.drawLine(c * TAM, 0, c * TAM, altoTablero);
        }

        // Celdas fijas
        Tablero tablero = motor.getTablero();
        Color colorFijo = config.isPersonalizado() && !"ORIGINAL".equalsIgnoreCase(config.getColorSeleccionado())
                ? traducirColor(config.getColorSeleccionado())
                : Color.GRAY;

        g.setColor(colorFijo);
        for (int fila = 0; fila < Tablero.FILAS; fila++) {
            for (int columna = 0; columna < Tablero.COLUMNAS; columna++) {
                if (tablero.getCelda(fila, columna) == 1) {
                    g.fillRect(columna * TAM + 1, fila * TAM + 1, TAM - 2, TAM - 2);
                }
            }
        }

        // Figura activa
        Figura figura = motor.getFiguraActual();
        if (figura != null && !motor.getEstado().isTerminado()) {
            g.setColor(traducirColor(figura.getColor()));
            List<Celda> celdasFigura = figura.celdasEnTablero();
            for (int i = 0; i < celdasFigura.size(); i++) {
                Celda c = celdasFigura.get(i);
                if (c.getFila() >= 0 && c.getFila() < Tablero.FILAS
                        && c.getColumna() >= 0 && c.getColumna() < Tablero.COLUMNAS) {
                    g.fillRect(c.getColumna() * TAM + 1, c.getFila() * TAM + 1, TAM - 2, TAM - 2);
                }
            }
        }

        // Relleno de cuadros al perder (de abajo hacia arriba)
        if (animacionGameOverActiva && filaLlenadoGameOver >= 0) {
            g.setColor(new Color(120, 120, 130));
            for (int fila = Tablero.FILAS - 1; fila >= filaLlenadoGameOver; fila--) {
                for (int columna = 0; columna < Tablero.COLUMNAS; columna++) {
                    g.fillRect(columna * TAM + 1, fila * TAM + 1, TAM - 2, TAM - 2);
                }
            }
        } else if (motor.getEstado().isTerminado() && dialogoGameOverMostrado) {
            g.setColor(new Color(120, 120, 130));
            for (int fila = 0; fila < Tablero.FILAS; fila++) {
                for (int columna = 0; columna < Tablero.COLUMNAS; columna++) {
                    g.fillRect(columna * TAM + 1, fila * TAM + 1, TAM - 2, TAM - 2);
                }
            }
        }

        // Panel lateral derecho
        int xPanel = anchoTablero + 14;
        int wCaja = ANCHO_PANEL - 28;
        EstadoJuego estado = motor.getEstado();

        dibujarCajaLateral(g, xPanel, 10, wCaja, 48, "JUGADOR", estadisticas.getJugadorActual(), new Color(140, 220, 255));
        dibujarCajaLateral(g, xPanel, 64, wCaja, 50, "PUNTOS", String.valueOf(estado.getPuntos()), Color.WHITE);
        dibujarCajaLateral(g, xPanel, 120, wCaja, 50, "NIVEL", String.valueOf(estado.getNivel()), Color.CYAN);
        dibujarCajaLateral(g, xPanel, 176, wCaja, 50, "LINEAS", String.valueOf(estado.getLineas()), Color.YELLOW);

        String modo = motor.getModoActual();
        Color colorModo = "Asistido".equals(modo) ? Color.GREEN
                : "Desafiante".equals(modo) ? Color.ORANGE
                : "Personalizado".equals(modo) ? new Color(180, 120, 255)
                : Color.WHITE;
        dibujarCajaLateral(g, xPanel, 232, wCaja, 50, "MODO", modo, colorModo);

        // Cuadro de muestra sin texto (solo figura centrada)
        Figura muestra = crearCopiaLimpia(obtenerFiguraSiguienteMuestra());
        dibujarMuestraFigura(g, muestra, xPanel, 290, wCaja, 74);

        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("VOL: " + controlAudio.getPorcentajeVolumen() + "% (-/+/M)", xPanel, altoTablero - 72);
        g.drawString("← → : Mover", xPanel, altoTablero - 54);
        g.drawString("↑   : Rotar", xPanel, altoTablero - 36);
        g.drawString("↓   : Bajar", xPanel, altoTablero - 18);
    }

    private void dibujarCajaLateral(Graphics g, int x, int y, int w, int h, String titulo, String valor, Color colorValor) {
        g.setColor(new Color(30, 30, 38));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(90, 90, 110));
        g.drawRect(x, y, w, h);

        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font("Arial", Font.BOLD, 11));
        g.drawString(titulo, x + 10, y + 15);

        g.setColor(colorValor);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString(valor, x + 10, y + 37);
    }
}