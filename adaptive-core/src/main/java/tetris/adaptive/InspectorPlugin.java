package tetris.adaptive;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Reflection caps. 1 y 2: inspección de clase, métodos, campos, modificadores y anotaciones.
 */
public final class InspectorPlugin {

    private InspectorPlugin() {
    }

    public static List<String> describir(Class<?> tipo) {
        List<String> detalles = new ArrayList<>();
        detalles.add("Clase: " + tipo.getName());

        for (Method metodo : tipo.getDeclaredMethods()) {
            detalles.add("Método: " + metodo.getName() + " / " + Modifier.toString(metodo.getModifiers()));
        }

        for (Field campo : tipo.getDeclaredFields()) {
            detalles.add("Campo: " + campo.getName() + " / " + Modifier.toString(campo.getModifiers()));
        }

        for (Annotation anotacion : tipo.getAnnotations()) {
            detalles.add("Anotación: " + anotacion.annotationType().getSimpleName());
        }

        return List.copyOf(detalles);
    }

    public static Object invocar(
        Object objetivo,
        String nombreMetodo,
        Class<?>[] tiposParametros,
        Object... argumentos
    ) throws ReflectiveOperationException {
        return objetivo.getClass()
            .getMethod(nombreMetodo, tiposParametros)
            .invoke(objetivo, argumentos);
    }
}