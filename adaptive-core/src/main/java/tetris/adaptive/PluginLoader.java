package tetris.adaptive;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ServiceLoader;
import tetris.pluginapi.GeneradorPlugin;

/**
 * Reflection caps. 3 y 6: Class.forName, Constructor, ClassLoader y ServiceLoader.
 */
public final class PluginLoader {

    private final ClassLoader loader;

    public PluginLoader(ClassLoader loader) {
        this.loader = Objects.requireNonNull(loader);
    }

    public GeneradorPlugin cargar(String nombreClase) throws ReflectiveOperationException {
        Class<?> clasePlugin = Class.forName(nombreClase, true, loader);
        if (!GeneradorPlugin.class.isAssignableFrom(clasePlugin)) {
            throw new IllegalArgumentException("El plugin no implementa GeneradorPlugin");
        }
        Constructor<?> constructor = clasePlugin.getDeclaredConstructor();
        return (GeneradorPlugin) constructor.newInstance();
    }

    public List<GeneradorPlugin> descubrir() {
        List<GeneradorPlugin> plugins = new ArrayList<>();
        ServiceLoader.load(GeneradorPlugin.class, loader).forEach(plugins::add);
        return List.copyOf(plugins);
    }
}