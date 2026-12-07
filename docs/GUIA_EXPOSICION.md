# Guía de exposición y defensa

## Presentación (8–10 minutos)
1. Problema: un Tetris tradicional tiene una sola política de generación; se busca permitir estrategias intercambiables y adaptación.
2. Arquitectura: explicar `domain`, `plugin-api`, `adaptive-core`, `plugins-java`, `plugins-scala`, `persistence` y `launcher`.
3. POO: contrato, polimorfismo y desacoplamiento.
4. Reflection: `Class.forName`, `Constructor.newInstance`, inspección de campos/métodos y anotaciones.
5. Proxy: `ProxyRegistro` intercepta `siguienteFigura` y cuenta llamadas.
6. Scala: class/object, funciones, Map de funciones, trait, listas, colecciones inmutables, tuplas y pattern matching.
7. Java–Scala: la clase Scala implementa interfaz Java en la misma JVM y publica metadatos.
8. Persistencia: JDBC crea tabla SQLite e inserta/consulta partidas con PreparedStatement.
9. Pruebas y límites: explicar qué se prueba y por qué no se usa generación de bytecode, serialización XML ni tipos existenciales.

## Preguntas probables
- ¿Por qué una interfaz? Para que el motor dependa de un contrato, no de una clase concreta.
- ¿Qué aporta Reflection? Permite inspeccionar, localizar y construir plugins en ejecución.
- ¿Qué hace ServiceLoader? Descubre implementaciones registradas en `META-INF/services`.
- ¿Para qué sirve Proxy? Intercepta llamadas para registrar métricas sin modificar el plugin.
- ¿Por qué Scala puede implementar Java? Ambos compilan a bytecode compatible con la JVM.
- ¿Por qué JDBC? Estandariza la conexión y operaciones SQL; SQLite guarda datos localmente.
- ¿Qué es la Ley de Amdahl? El beneficio global de acelerar una parte está limitado por la fracción que no se acelera.

## Demostración sugerida
Arrancar el juego, mostrar el plugin detectado, ejecutar `BenchmarkReflexion`, finalizar una partida y consultar el archivo SQLite. Ejecutar `mvnw.cmd clean verify` desde la raíz.
