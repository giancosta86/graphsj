package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.helios.mathutils.Numbers

case class ActivityStats(
                        earlyStartTime: Weight,
                        lateStartTime: Weight
                        ) {
  require(earlyStartTime <= lateStartTime)

  val float: Weight =
    lateStartTime - earlyStartTime

  val isCritical: Boolean =
    float == 0

  override def toString: String =
    if (isCritical)
      Numbers.smartString(earlyStartTime) + "*"
    else
      s"[${Numbers.smartString(earlyStartTime)};${Numbers.smartString(lateStartTime)}]"
}
