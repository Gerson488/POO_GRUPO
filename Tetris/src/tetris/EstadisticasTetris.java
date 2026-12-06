package tetris;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EstadisticasTetris {
    public static class Registro {
        public final String nombre;
        public final int puntos;
        public final int nivel;
        public final int lineas;

        public Registro(String nombre, int puntos, int nivel, int lineas) {
            this.nombre = nombre;
            this.puntos = puntos;
            this.nivel = nivel;
            this.lineas = lineas;
        }
    }

    private static final String ARCHIVO_RANKING = "Tetris/ranking_tetris.txt";
    private final List<Registro> registros = new ArrayList<>();
    private String jugadorActual = "JUGADOR";

    public EstadisticasTetris() {
        cargar();
    }

    public String getJugadorActual() {
        return jugadorActual;
    }

    public void setJugadorActual(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            this.jugadorActual = "JUGADOR";
        } else {
            this.jugadorActual = nombre.trim().toUpperCase();
        }
    }

    public void registrarPartida(int puntos, int nivel, int lineas) {
        registros.add(new Registro(jugadorActual, puntos, nivel, lineas));
        registros.sort(Comparator.comparingInt((Registro r) -> r.puntos).reversed());
        if (registros.size() > 10) {
            registros.subList(10, registros.size()).clear();
        }
        guardar();
    }

    public List<Registro> getTopRegistros() {
        return new ArrayList<>(registros);
    }

    private void guardar() {
        try {
            File f = new File(ARCHIVO_RANKING);
            if (f.getParentFile() != null) {
                f.getParentFile().mkdirs();
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
                for (Registro r : registros) {
                    bw.write(r.nombre + ";" + r.puntos + ";" + r.nivel + ";" + r.lineas);
                    bw.newLine();
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void cargar() {
        registros.clear();
        File f = new File(ARCHIVO_RANKING);
        if (!f.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(";");
                if (partes.length >= 4) {
                    registros.add(new Registro(
                            partes[0],
                            Integer.parseInt(partes[1]),
                            Integer.parseInt(partes[2]),
                            Integer.parseInt(partes[3])
                    ));
                }
            }
            registros.sort(Comparator.comparingInt((Registro r) -> r.puntos).reversed());
        } catch (Exception ignored) {
        }
    }
}
