package tetris.plugins
import java.util.concurrent.ThreadLocalRandom
import tetris._
import tetris.pluginapi.{GeneradorPlugin, MetadatosPlugin, PluginInfo}
/** Implementación alineada con Scala caps. 4, 8, 10, 12, 16, 17 y 29. */
@PluginInfo(id = "generador-desafiante-scala", nombre = "Generador desafiante Scala", version = "1.0")
final class GeneradorDesafiante() extends GeneradorPlugin with MetadatosPlugin with AnalisisSuperficie {
  private val estrategias: Map[Int, List[Int] => Int] = Map(
    0 -> ((xs: List[Int]) => xs.headOption.getOrElse(0)),
    1 -> ((xs: List[Int]) => xs.sum),
    2 -> ((xs: List[Int]) => xs.maxOption.getOrElse(0))
  )
  private val constructores: List[(Int, Int => Figura)] = List(
    (0, (c: Int) => new FiguraCuadrado(0,c)), (1, (c: Int) => new FiguraJ(0,c)),
    (2, (c: Int) => new FiguraL(0,c)), (3, (c: Int) => new FiguraLinea(0,c)),
    (4, (c: Int) => new FiguraS(0,c)), (5, (c: Int) => new FiguraT(0,c)),
    (6, (c: Int) => new FiguraZ(0,c))
  )
  override def siguienteFigura(tablero: Tablero, nivel: Int): Figura = {
    val metricas = constructores.map { case (id, _) => id }.sliding(2).map(_.sum).toList
    val selector = estrategias((nivel.abs % estrategias.size))(metricas)
    val elegido = constructores.zipWithIndex.filter { case ((id,_),_) => id == (selector.abs % 7) }
      .headOption.map(_._1._2).getOrElse(constructores(ThreadLocalRandom.current().nextInt(constructores.size))._2)
    elegido(Tablero.COLUMNAS / 2)
  }
  override def getId(): String = "generador-desafiante-scala"
  override def getNombre(): String = "Generador desafiante Scala"
  override def getVersion(): String = "1.0"
  override def getAutor(): String = "Equipo Tetris"
  override def getDescripcion(): String = "Plugin Scala con class/object compañero, funciones, trait, colecciones y pattern matching."
}
object GeneradorDesafiante {
  def crear(): GeneradorDesafiante = new GeneradorDesafiante()
  def resumenPuntajes(puntajes: List[(String, Int)]): List[(String, Int)] =
    puntajes.filter(_._2 >= 0).sortBy { case (tipo, puntos) => (-puntos, tipo) }.take(5)
}
