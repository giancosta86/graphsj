package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.facets.Weight
import info.gianlucacosta.helios.maths.DoubleUtils._

sealed trait Tag {
  protected val sign: String
  val vertex: FordFulkersonRuntimeVertex
  val delta: Weight

  override def toString: String =
    s"[${sign}${vertex.name};${delta.toSmartString}]"
}

case class Plus(
                 vertex: FordFulkersonRuntimeVertex,
                 delta: Weight
               ) extends Tag {
  override protected val sign: String =
    "+"
}

case class Minus(
                  vertex: FordFulkersonRuntimeVertex,
                  delta: Weight
                ) extends Tag {
  override protected val sign: String =
    "-"
}