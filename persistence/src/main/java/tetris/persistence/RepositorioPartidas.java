package tetris.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;

/** Persistencia local de partidas en CSV UTF-8. */
public final class RepositorioPartidas {
    private static final String CABECERA = "fecha,jugador,puntos,lineas,nivel";
    private final Path archivo;

    public RepositorioPartidas() { this(Path.of("data", "partidas.csv")); }
    public RepositorioPartidas(Path archivo) { this.archivo = archivo; }

    public synchronized void guardar(RegistroPartida registro) throws IOException {
        Path padre = archivo.toAbsolutePath().getParent();
        if (padre != null) Files.createDirectories(padre);
        boolean nuevo = !Files.exists(archivo) || Files.size(archivo) == 0;
        try (var writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (nuevo) { writer.write(CABECERA); writer.newLine(); }
            writer.write(registro.comoCsv()); writer.newLine();
        }
    }

    public synchronized List<RegistroPartida> listar() throws IOException {
        if (!Files.exists(archivo)) return List.of();
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        return lineas.stream().skip(lineas.isEmpty() ? 0 : 1).filter(s -> !s.isBlank())
                .map(RegistroPartida::desdeCsv).toList();
    }

    public synchronized List<RegistroPartida> mejores(int limite) throws IOException {
        if (limite < 0) throw new IllegalArgumentException("El límite no puede ser negativo.");
        return listar().stream().sorted(Comparator.comparingInt(RegistroPartida::puntos).reversed()
                .thenComparing(RegistroPartida::fecha)).limit(limite).toList();
    }

    public Path getArchivo() { return archivo; }
}
