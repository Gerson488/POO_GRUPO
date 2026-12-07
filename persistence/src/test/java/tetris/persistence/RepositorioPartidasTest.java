package tetris.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class RepositorioPartidasTest {
    @TempDir Path temporal;
    @Test void guardaYLeePartidasConComasEnElNombre() throws Exception {
        var repo = new RepositorioPartidas(temporal.resolve("partidas.csv"));
        repo.guardar(new RegistroPartida(LocalDateTime.of(2026, 12, 3, 10, 30), "Edwin, jugador", 1200, 4, 1));
        assertEquals("Edwin, jugador", repo.listar().get(0).jugador());
        assertEquals(1200, repo.mejores(1).get(0).puntos());
    }
    @Test void rechazaEstadisticasNegativas() {
        assertThrows(IllegalArgumentException.class, () -> new RegistroPartida(LocalDateTime.now(), "A", -1, 0, 1));
    }
}
