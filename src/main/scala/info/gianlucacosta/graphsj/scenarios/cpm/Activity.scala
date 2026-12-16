package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.facets.Weight
import info.gianlucacosta.helios.maths.DoubleUtils._

case class Activity(
                   name: String,
                   duration: Weight
                   ) {
  require(name.nonEmpty)
  require(duration > 0)

  override def toString: String =
    s"${name}: ${duration.toSmartString}"
}
