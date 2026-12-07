# Arquitectura

```text
launcher
 ├── domain
 ├── plugin-api ── domain (tipos de piezas/tablero del contrato actual)
 ├── adaptive-core ── plugin-api
 ├── plugins-java ── plugin-api
 ├── plugins-scala ── plugin-api + Scala 2.13
 └── persistence ── JDBC SQLite
```

`GeneradorPlugin` es el punto de extensión. Java y Scala implementan la misma interfaz. `PluginLoader` ilustra carga reflectiva y `ServiceLoader` permite descubrimiento por descriptor. `ProxyRegistro` decora el contrato para contar llamadas sin alterar las implementaciones. `RepositorioJDBC` persiste partidas en SQLite con consultas parametrizadas.

El dominio del Tetris permanece separado de las tecnologías de carga y almacenamiento. La GUI pertenece a launcher.
