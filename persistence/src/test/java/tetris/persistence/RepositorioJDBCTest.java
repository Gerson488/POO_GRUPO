package tetris.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

class RepositorioJDBCTest {
    @TempDir Path temp;

    @Test void guardaYConsultaPuntajes() throws Exception {
        try (RepositorioJDBC repo = new RepositorioJDBC(temp.resolve("db/partidas.sqlite"))) {
            repo.guardar("Ana", 1200, 8, 3);
            repo.guardar("Luis", 700, 5, 2);
            assertEquals(2, repo.mejoresPuntajes(10).size());
            assertTrue(repo.mejoresPuntajes(1).get(0).startsWith("Ana | 1200"));
        }
    }

    @Test void rechazaLimiteInvalido() throws Exception {
        try (RepositorioJDBC repo = new RepositorioJDBC(temp.resolve("db/partidas.sqlite"))) {
            assertThrows(IllegalArgumentException.class, () -> repo.mejoresPuntajes(0));
        }
    }

    @Test void retornaListaVaciaCuandoNoHayPartidas() throws Exception {
        try (RepositorioJDBC repo = new RepositorioJDBC(temp.resolve("db/vacia.sqlite"))) {
            assertTrue(repo.mejoresPuntajes(5).isEmpty());
        }
    }
}
