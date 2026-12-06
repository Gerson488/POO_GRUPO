package tetris.launcher;

import org.junit.jupiter.api.Test;
import tetris.pluginapi.GeneradorPlugin;
import java.util.ServiceLoader;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CargadorPluginsTest {
    @Test void serviceLoaderEncuentraPluginScala() {
        List<GeneradorPlugin> plugins = ServiceLoader.load(GeneradorPlugin.class)
                .stream().map(ServiceLoader.Provider::get).toList();
        assertTrue(plugins.stream().anyMatch(p -> p.getId().equals("generador-scala")),
                "Debe descubrirse el plugin Scala");
        assertTrue(plugins.stream().anyMatch(p -> p.getId().equals("generador-desafiante-scala")),
                "Debe descubrirse la estrategia desafiante Scala");
    }

    @Test void cargadorEntregaUnGenerador() {
        assertNotNull(CargadorPlugins.cargarGenerador());
    }
}
