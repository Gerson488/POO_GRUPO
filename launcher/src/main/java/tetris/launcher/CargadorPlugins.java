package tetris.launcher;

import tetris.GeneradorFiguras;
import tetris.GeneradorBolsa;
import tetris.adaptive.PluginLoader;
import tetris.adaptive.ProxyRegistro;
import tetris.pluginapi.GeneradorPlugin;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Descubre plugins con ServiceLoader y los envuelve en un proxy de métricas. */
public final class CargadorPlugins {
    private static final Logger LOG = Logger.getLogger(CargadorPlugins.class.getName());
    private CargadorPlugins() { }

    public static GeneradorFiguras cargarGenerador() {
        try {
            PluginLoader loader = new PluginLoader(Thread.currentThread().getContextClassLoader());
            return loader.descubrir().stream().findFirst().map(plugin -> {
                LOG.info(() -> "Plugin activo: " + plugin.getNombre() + " v" + plugin.getVersion()
                        + " (" + plugin.getId() + ")");
                return (GeneradorFiguras) ProxyRegistro.envolver(plugin);
            }).orElseGet(() -> {
                LOG.warning("No se encontró plugin; se utilizará GeneradorBolsa.");
                return new GeneradorBolsa();
            });
        } catch (RuntimeException ex) {
            LOG.log(Level.WARNING, "No se pudo cargar el plugin. Se usará el generador Java.", ex);
            return new GeneradorBolsa();
        }
    }
}
