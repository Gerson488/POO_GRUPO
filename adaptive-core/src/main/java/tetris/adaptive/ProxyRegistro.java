package tetris.adaptive;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.LongAdder;
import tetris.pluginapi.GeneradorPlugin;

/**
 * Proxy dinámico (Reflection cap. 4) que registra llamadas sin modificar el plugin.
 */
public final class ProxyRegistro implements InvocationHandler {

    private final Object destino;
    private final LongAdder llamadas = new LongAdder();

    private ProxyRegistro(Object destino) {
        this.destino = destino;
    }

    public static GeneradorPlugin envolver(GeneradorPlugin plugin) {
        return (GeneradorPlugin) Proxy.newProxyInstance(
            plugin.getClass().getClassLoader(),
            new Class<?>[]{ GeneradorPlugin.class },
            new ProxyRegistro(plugin)
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("siguienteFigura".equals(method.getName())) {
            llamadas.increment();
        }
        try {
            return method.invoke(destino, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    public long totalLlamadas() {
        return llamadas.sum();
    }
}