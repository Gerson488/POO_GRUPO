package tetris.plugins

import java.util.concurrent.ThreadLocalRandom
import tetris.{Figura, FiguraCuadrado, FiguraJ, FiguraL, FiguraLinea, FiguraS, FiguraT, FiguraZ, Tablero}
import tetris.pluginapi.{GeneradorPlugin, MetadatosPlugin}

/** Plugin real en Scala: selecciona una de las siete piezas usando una colección inmutable
  * y pattern matching. El contrato público continúa siendo una interfaz Java.
  */
final class GeneradorScala extends GeneradorPlugin with MetadatosPlugin {
  private val constructores: Vector[Int => Figura] = Vector(
    c => new FiguraCuadrado(0, c),
    c => new FiguraJ(0, c),
    c => new FiguraL(0, c),
    c => new FiguraLinea(0, c),
    c => new FiguraS(0, c),
    c => new FiguraT(0, c),
    c => new FiguraZ(0, c)
  )

  override def siguienteFigura(tablero: Tablero, nivel: Int): Figura = {
    val indice = ThreadLocalRandom.current().nextInt(constructores.size)
    val columna = indice match {
      case 0 => Tablero.COLUMNAS / 2
      case n if n % 2 == 0 => Tablero.COLUMNAS / 2 - 1
      case _ => Tablero.COLUMNAS / 2
    }
    constructores(indice)(columna)
  }

  override def getId(): String = "generador-scala"
  override def getNombre(): String = "Generador Scala"
  override def getVersion(): String = "1.0.0"
  override def getAutor(): String = "Equipo Tetris Adaptativo"
  override def getDescripcion(): String = "Generador de piezas implementado en Scala 2.13 con Vector inmutable y pattern matching."
}
