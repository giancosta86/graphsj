package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.helios.mathutils.Numbers

sealed trait Tag {
  protected val sign: String
  protected val vertex: FordFulkersonRuntimeVertex
  protected val delta: Weight

  override def toString: String =
    s"[${sign}${vertex.name};${Numbers.smartString(delta)}]"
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