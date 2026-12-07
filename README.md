# Tetris Adaptativo (Java + Scala)

Tetris Adaptativo (Java + Scala) es el proyecto final del curso de Programación Orientada a Objetos, construido a partir de un juego de Tetris en Swing y organizado en módulos Maven para separar el dominio con piezas, tablero, reglas, monitor y motor en `domain`, los contratos y metadatos con `GeneradorPlugin` y `@PluginInfo` en `plugin-api`, la carga dinámica y reflexión con `ServiceLoader`, `Class.forName`, `Constructor`, inspección de clases, proxy dinámico y pruebas de rendimiento en `adaptive-core`, el generador en Java en `plugins-java`, los generadores en Scala (`GeneradorScala`, `GeneradorDesafiante` y `AnalisisSuperficie`) junto a su registro de servicio en `plugins-scala`, el guardado y consulta de partidas en CSV (`data/partidas.csv`) y SQLite por JDBC (`RepositorioJDBC` y `schema.sql`) en `persistence`, y la ventana Swing (`VentanaTetris`), carga de plugins y clase principal (`Tetris`) en `launcher`.

## Compilación y ejecución
Con el JDK configurado, compila y verifica usando el Maven Wrapper:
- Windows: `mvnw.cmd clean verify`
- Linux / macOS: `./mvnw clean verify`

Ejecuta el JAR generado con:
`java -jar launcher/target/launcher-1.0-SNAPSHOT.jar`

Ten en cuenta que lanzar `Tetris` directo desde el IDE sin compilar antes con Maven puede hacer que falle `ServiceLoader` si faltan las clases de Scala compiladas.

## Configuración y documentación
Las variables de entorno de ejemplo están en `.env.example`, el esquema SQL en `persistence/src/main/resources/db/schema.sql`, la documentación, diagramas y reportes en `docs/`, y la configuración de Doxygen en `Doxyfile`.