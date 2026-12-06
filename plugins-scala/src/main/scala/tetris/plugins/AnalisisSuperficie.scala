package tetris.plugins
import scala.annotation.tailrec
/** Trait del capítulo 12: análisis reutilizable de una superficie representada por filas. */
trait AnalisisSuperficie {
  protected def huecosPorFila(filas: List[List[Int]]): List[Int] =
    filas.map(f => if (f.isEmpty) 0 else f.length - f.count(_ != 0))
  protected def totalHuecos(filas: List[List[Int]]): Int = {
    @tailrec def acumular(resto: List[List[Int]], total: Int): Int = resto match {
      case Nil => total
      case fila :: cola => acumular(cola, total + (if (fila.isEmpty) 0 else fila.length - fila.count(_ != 0)))
    }
    acumular(filas, 0)
  }
}