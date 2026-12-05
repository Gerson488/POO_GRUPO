package tetris.persistence;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/** Registro inmutable de una partida finalizada >:3 */
public record RegistroPartida(LocalDateTime fecha, String jugador, int puntos, int lineas, int nivel) {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public RegistroPartida {
        Objects.requireNonNull(fecha, "fecha");
        jugador = Objects.requireNonNullElse(jugador, "Jugador").replaceAll("[\\r\\n]", " ").trim();
        if (jugador.isEmpty()) jugador = "Jugador";
        if (puntos < 0 || lineas < 0 || nivel < 1) throw new IllegalArgumentException("Las estadísticas no pueden ser negativas.");
    }

    public String comoCsv() {
        return FORMATO.format(fecha) + ",\"" + jugador.replace("\"", "\"\"") + "\"," + puntos + "," + lineas + "," + nivel;
    }

    public static RegistroPartida desdeCsv(String linea) {
        // El lector admite comas y comillas en el nombre mediante un parser CSV pequeño.
        java.util.List<String> campos = new java.util.ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char ch = linea.charAt(i);
            if (ch == '"') {
                if (entreComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') { actual.append('"'); i++; }
                else entreComillas = !entreComillas;
            } else if (ch == ',' && !entreComillas) { campos.add(actual.toString()); actual.setLength(0); }
            else actual.append(ch);
        }
        campos.add(actual.toString());
        if (campos.size() != 5) throw new IllegalArgumentException("Registro CSV inválido: " + linea);
        return new RegistroPartida(LocalDateTime.parse(campos.get(0), FORMATO), campos.get(1),
                Integer.parseInt(campos.get(2)), Integer.parseInt(campos.get(3)), Integer.parseInt(campos.get(4)));
    }
}
