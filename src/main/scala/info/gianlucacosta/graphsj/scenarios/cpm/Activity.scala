package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.helios.mathutils.Numbers

case class Activity(
                   name: String,
                   duration: Weight
                   ) {
  require(name.nonEmpty)
  require(duration > 0)

  override def toString: String =
    s"${name}, ${Numbers.smartString(duration)}"
}
