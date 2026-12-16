package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.facets.Weight
import info.gianlucacosta.helios.maths.DoubleUtils._

case class ActivityStats(
                        earlyStartTime: Weight,
                        lateStartTime: Weight
                        ) {
  require(earlyStartTime >= 0)

  require(earlyStartTime <= lateStartTime)

  val float: Weight =
    lateStartTime - earlyStartTime

  val isCritical: Boolean =
    float == 0

  override def toString: String =
    if (isCritical)
      earlyStartTime.toSmartString + "*"
    else
      s"[E:${earlyStartTime.toSmartString}; L:${lateStartTime.toSmartString}]"
}
