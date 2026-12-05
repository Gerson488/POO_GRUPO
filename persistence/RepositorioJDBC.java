package tetris.persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.Instant;
import java.util.*;

/** Repositorio JDBC SQLite: guarda partidas y consulta los mejores puntajes. */
public final class RepositorioJDBC implements AutoCloseable {
    private final Connection connection;

    public RepositorioJDBC(Path archivo) throws SQLException {
        Objects.requireNonNull(archivo, "archivo");
        try {
            Path absolute = archivo.toAbsolutePath();
            if (absolute.getParent() != null) Files.createDirectories(absolute.getParent());
            connection = DriverManager.getConnection("jdbc:sqlite:" + absolute);
        } catch (java.io.IOException ex) {
            throw new SQLException("No se pudo crear el directorio de la base de datos", ex);
        }
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS partidas (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  fecha TEXT NOT NULL,
                  jugador TEXT NOT NULL,
                  puntaje INTEGER NOT NULL CHECK (puntaje >= 0),
                  lineas INTEGER NOT NULL CHECK (lineas >= 0),
                  nivel INTEGER NOT NULL CHECK (nivel >= 1)
                )
                """);
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_partidas_puntaje ON partidas(puntaje DESC)");
        }
    }

    public void guardar(String jugador, int puntaje, int lineas, int nivel) throws SQLException {
        if (puntaje < 0 || lineas < 0 || nivel < 1)
            throw new IllegalArgumentException("Puntaje y líneas deben ser >= 0; nivel debe ser >= 1");
        String sql = "INSERT INTO partidas(fecha,jugador,puntaje,lineas,nivel) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, Instant.now().toString());
            ps.setString(2, jugador == null || jugador.isBlank() ? "Jugador" : jugador);
            ps.setInt(3, puntaje);
            ps.setInt(4, lineas);
            ps.setInt(5, nivel);
            ps.executeUpdate();
        }
    }

    public List<String> mejoresPuntajes(int limite) throws SQLException {
        if (limite < 1) throw new IllegalArgumentException("El límite debe ser positivo");
        List<String> filas = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT jugador,puntaje,fecha FROM partidas ORDER BY puntaje DESC,id DESC LIMIT ?")) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) filas.add(rs.getString("jugador") + " | "
                        + rs.getInt("puntaje") + " | " + rs.getString("fecha"));
            }
        }
        return List.copyOf(filas);
    }

    @Override public void close() throws SQLException { connection.close(); }
}
