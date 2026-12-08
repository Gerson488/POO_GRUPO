package tetris.adaptive;

import java.lang.reflect.Method;

/**
 * Benchmark didáctico cap. 9: llamada directa frente a Method.invoke.
 */
public final class BenchmarkReflexion {

    public static class Operacion {

        public int sumar(int a, int b) {
            return a + b;
        }
    }

    public static void main(String[] args) throws Exception {
        Operacion operacion = new Operacion();
        Method metodoSumar = Operacion.class.getMethod("sumar", int.class, int.class);

        int iteraciones = 500_000;
        int checksum = 0;

        long inicio = System.nanoTime();
        for (int i = 0; i < iteraciones; i++) {
            checksum += operacion.sumar(i, 1);
        }
        long duracionDirecta = System.nanoTime() - inicio;

        inicio = System.nanoTime();
        for (int i = 0; i < iteraciones; i++) {
            checksum += (int) metodoSumar.invoke(operacion, i, 1);
        }
        long duracionReflectiva = System.nanoTime() - inicio;

        System.out.printf(
            "Directa: %d ns; Reflection: %d ns; checksum=%d%n",
            duracionDirecta,
            duracionReflectiva,
            checksum
        );
        System.out.println(
            "Microbenchmark orientativo; el calentamiento JIT y la Ley de Amdahl afectan la medición."
        );
    }
}