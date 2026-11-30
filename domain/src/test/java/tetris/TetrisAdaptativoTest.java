package tetris;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TetrisAdaptativoTest {

    @Test
    public void testColisionConBordes() {
        Tablero tablero = new Tablero();
        FiguraLinea linea = new FiguraLinea(1, 1);

        linea.moverIzquierda();
        assertFalse(tablero.figuraCabe(linea), "La figura no debe salirse por el borde izquierdo");

        linea.moverDerecha();
        assertTrue(tablero.figuraCabe(linea), "La figura debe caber dentro de los límites");
    }

    @Test
    public void testEliminarLineasCompletas() {
        Tablero tablero = new Tablero();

        for (int col = 0; col < Tablero.COLUMNAS; col += 2) {
            FiguraCuadrado cuadro = new FiguraCuadrado(18, col);
            tablero.fijarFigura(cuadro);
        }

        int lineasBorradas = tablero.eliminarLineasCompletas();
        assertEquals(2, lineasBorradas, "Deben eliminarse exactamente 2 líneas completas");
        assertTrue(tablero.estaLibre(19, 0), "La fila inferior debe quedar vacía tras borrar");
    }

    @Test
    public void testMonitorTableroAlturaYHuecos() {
        Tablero tablero = new Tablero();
        MonitorTablero monitor = new MonitorTablero();

        FiguraCuadrado cuadroAlto = new FiguraCuadrado(16, 0);
        tablero.fijarFigura(cuadroAlto);

        assertEquals(4, monitor.calcularAlturaMaxima(tablero), "La altura máxima desde la base debe ser 4");
        assertEquals(4, monitor.contarHuecos(tablero), "Deben detectarse 4 huecos atrapados debajo del cuadrado");
    }

    @Test
    public void testPolimorfismoGeneradores() {
        Tablero tablero = new Tablero();
        List<GeneradorFiguras> estrategias = Arrays.asList(
            new GeneradorAleatorio(),
            new GeneradorBolsa(),
            new GeneradorGeneroso(),
            new GeneradorDesafiante()
        );

        for (GeneradorFiguras generador : estrategias) {
            Figura f = generador.siguienteFigura(tablero, 1);
            assertNotNull(f, "Cada estrategia debe entregar una figura válida");
            assertTrue(tablero.figuraCabe(f), "Toda figura generada debe caber en un tablero vacío");
        }
    }

    @Test
    public void testAdaptacionAutomaticaAModoAsistido() {
        MotorDeJuego motor = new MotorDeJuego(new GeneradorBolsa());
        assertEquals("Normal", motor.getModoActual());

        FiguraCuadrado bloqueAlto = new FiguraCuadrado(6, 4);
        motor.getTablero().fijarFigura(bloqueAlto);

        for (int i = 0; i < 25; i++) {
            motor.avanzarTick();
        }

        assertEquals("Asistido", motor.getModoActual(), "El motor debe cambiar automáticamente a modo Asistido ante altura >= 12");
    }

    @Test
    public void testConsultasFuncionalesTablero() {
        Tablero tablero = new Tablero();
        assertTrue(tablero.buscarPrimeraFilaCompleta().isEmpty(), "Un tablero vacío no debe tener filas llenas");

        for (int col = 0; col < Tablero.COLUMNAS; col += 2) {
            tablero.fijarFigura(new FiguraCuadrado(18, col));
        }

        long ocupadas = tablero.contarCeldas(valor -> valor == 1);
        OptionalInt filaLlena = tablero.buscarPrimeraFilaCompleta();

        assertEquals(20, ocupadas, "Deben existir exactamente 20 celdas ocupadas");
        assertTrue(filaLlena.isPresent(), "Debe encontrarse una fila completa");
        assertEquals(18, filaLlena.getAsInt(), "La primera fila completa de arriba hacia abajo debe ser la 18");
    }
}