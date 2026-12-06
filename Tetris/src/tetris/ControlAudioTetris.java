package tetris;

import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

public class ControlAudioTetris {
    private static final String CARPETA_RECURSO = "/tetris/audio/";
    private static final String CARPETA_DISCO = "Tetris/src/tetris/audio/";
    private static final float FACTOR_MUSICA = 0.35f; // Ajusta entre 0.15f y 0.6f según tu gusto
    private static final float FACTOR_EFECTOS = 1.0f;
    private static final String[] ARCHIVOS_EFECTOS = {
            "mover.wav",
            "posicionar.wav",
            "linea.wav",
            "tetris.wav",
            "gameover.wav"
    };

    private final Map<String, Clip> cacheEfectos = new HashMap<>();
    private Clip musicaFondo;
    private boolean musicaActiva = true;
    private boolean enModoMenu = false;
    private float volumen = 0.8f; // 0.0f (0%) a 1.0f (100%)
    private float volumenAntesDeSilencio = 0.8f;

    public ControlAudioTetris() {
        precargarEfectos();
    }

    private void precargarEfectos() {
        for (String archivo : ARCHIVOS_EFECTOS) {
            Clip clip = cargarClip(archivo);
            if (clip != null) {
                aplicarVolumenAClip(clip, FACTOR_EFECTOS);
                cacheEfectos.put(archivo, clip);
            }
        }
    }

    public void iniciarMusicaMenu() {
        enModoMenu = true;
        if (!musicaActiva) {
            return;
        }
        reproducirLoop("musica_menu.wav");
    }

    public void iniciarMusicaJuego() {
        enModoMenu = false;
        if (!musicaActiva) {
            return;
        }
        reproducirLoop("musica_tetris.wav");
    }

    private void reproducirLoop(String nombreArchivo) {
        detenerMusica();
        Clip clipMusica = cargarClip(nombreArchivo);
        if (clipMusica == null) {
            return;
        }
        try {
            musicaFondo = clipMusica;
            aplicarVolumenAClip(musicaFondo, FACTOR_MUSICA);
            musicaFondo.loop(Clip.LOOP_CONTINUOUSLY);
            musicaFondo.start();
        } catch (Exception ignored) {
        }
    }

    public void detenerMusica() {
        if (musicaFondo != null) {
            try {
                musicaFondo.stop();
                musicaFondo.close();
            } catch (Exception ignored) {
            }
            musicaFondo = null;
        }
    }

    public void sonarMover() {
        reproducirEfecto("mover.wav");
    }

    public void sonarPosicionar() {
        reproducirEfecto("posicionar.wav");
    }

    public void sonarLineasEliminadas(int lineas) {
        if (lineas >= 3) {
            reproducirEfecto("tetris.wav");
        } else if (lineas > 0) {
            reproducirEfecto("linea.wav");
        }
    }

    public void sonarGameOver() {
        detenerMusica();
        reproducirEfecto("gameover.wav");
    }

    public void subirVolumen() {
        setVolumen(volumen + 0.1f);
    }

    public void bajarVolumen() {
        setVolumen(volumen - 0.1f);
    }

    public void alternarSilencio() {
        if (volumen > 0.001f) {
            volumenAntesDeSilencio = volumen;
            setVolumen(0.0f);
        } else {
            float restaurar = (volumenAntesDeSilencio > 0.001f) ? volumenAntesDeSilencio : 0.8f;
            setVolumen(restaurar);
        }
    }

    public void setVolumen(float nuevoVolumen) {
        this.volumen = Math.max(0.0f, Math.min(1.0f, Math.round(nuevoVolumen * 10.0f) / 10.0f));
        if (musicaFondo != null && musicaFondo.isOpen()) {
            aplicarVolumenAClip(musicaFondo, FACTOR_MUSICA);
        }
        for (Clip clip : cacheEfectos.values()) {
            if (clip != null && clip.isOpen()) {
                aplicarVolumenAClip(clip, FACTOR_EFECTOS);
            }
        }
    }

    public float getVolumen() {
        return volumen;
    }

    public int getPorcentajeVolumen() {
        return Math.round(volumen * 100f);
    }

    private void aplicarVolumenAClip(Clip clip, float multiplicador) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl ganancia = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float min = ganancia.getMinimum();
        float max = ganancia.getMaximum();
        float nivelEfectivo = volumen * multiplicador;

        if (nivelEfectivo <= 0.0001f) {
            ganancia.setValue(min);
            return;
        }

        float dB = (float) (20.0 * Math.log10(nivelEfectivo));
        dB = Math.max(min, Math.min(max, dB));
        ganancia.setValue(dB);
    }

    private void reproducirEfecto(String nombreArchivo) {
        if (volumen <= 0.0001f) {
            return;
        }
        Clip clip = cacheEfectos.get(nombreArchivo);
        if (clip == null || !clip.isOpen()) {
            clip = cargarClip(nombreArchivo);
            if (clip == null) {
                return;
            }
            cacheEfectos.put(nombreArchivo, clip);
        }
        try {
            if (clip.isRunning()) {
                clip.stop();
            }
            aplicarVolumenAClip(clip, FACTOR_EFECTOS);
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception ignored) {
        }
    }

    private Clip cargarClip(String nombreArchivo) {
        AudioInputStream stream = abrirStream(nombreArchivo);
        if (stream == null) {
            return null;
        }
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (Exception ignored) {
            return null;
        }
    }

    private AudioInputStream abrirStream(String nombreArchivo) {
        try {
            URL url = getClass().getResource(CARPETA_RECURSO + nombreArchivo);
            if (url != null) {
                return AudioSystem.getAudioInputStream(url);
            }
            File archivoLocal = new File(CARPETA_DISCO + nombreArchivo);
            if (archivoLocal.exists()) {
                return AudioSystem.getAudioInputStream(archivoLocal);
            }
            File archivoDesdeModulo = new File("src/tetris/audio/" + nombreArchivo);
            if (archivoDesdeModulo.exists()) {
                return AudioSystem.getAudioInputStream(archivoDesdeModulo);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public void setMusicaActiva(boolean activa) {
        this.musicaActiva = activa;
        if (!activa) {
            detenerMusica();
        } else if (enModoMenu) {
            iniciarMusicaMenu();
        } else {
            iniciarMusicaJuego();
        }
    }

    public boolean isMusicaActiva() {
        return musicaActiva;
    }
}