# Reporte de revisión y correcciones

## Correcciones aplicadas
- Se añadió la importación explícita de `java.lang.annotation.Annotation` en `InspectorPlugin`, necesaria para compilar la inspección de anotaciones.
- Se actualizó el descriptor `META-INF/services/tetris.pluginapi.GeneradorPlugin` para registrar tanto `GeneradorScala` como `GeneradorDesafiante`.
- Se reforzó la prueba de `ServiceLoader`: ahora verifica la presencia de ambos plugins sin depender del orden de descubrimiento.
- Se mejoró `RepositorioJDBC`: crea el directorio de la base de datos, valida datos de entrada, crea la tabla y un índice para consultar puntajes.
- Se añadieron pruebas JDBC de guardado, consulta ordenada y validación del límite.
- Se fijó explícitamente Scala 2.13.14 y la versión de bytecode Java 17 en la configuración del plugin Scala.

## Validaciones realizadas en este entorno
- El ZIP de entrada pudo abrirse y pasó la comprobación de integridad.
- Los archivos POM fueron analizados como XML válido.
- Se revisó que los módulos y archivos fuente requeridos estén presentes.
- Se intentó ejecutar `./mvnw clean verify`, pero el entorno no pudo resolver `repo.maven.apache.org` (error de DNS/ conexión). Por ello, no se declara una compilación completa ni pruebas Maven ejecutadas aquí.

## Verificación en Windows
Desde la carpeta raíz del proyecto, con JDK 17 instalado y conexión a Internet:

```bat
mvnw.cmd clean verify
```

Para iniciar el juego después de compilar:

```bat
java -jar launcher	arget\launcher-1.0-SNAPSHOT.jar
```

Si el nombre final del JAR difiere, revisar `launcher	arget`.

## Nota sobre el sílabo
La entrega incluye artefactos de proyecto y plantillas de trabajo. Commits, pull requests, revisiones de compañeros, issues y una demostración en vivo deben realizarse en el repositorio real del equipo; no se pueden fabricar como evidencia.
