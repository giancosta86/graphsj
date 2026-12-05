package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.{HasWeight, Weight}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc

class CpmRuntimeArc(algorithm: CpmAlgorithm)
  extends ClassicRuntimeArc(algorithm)
  with CpmArc
  with HasWeight {
  override def label: String = {
    val baseLabel =
      super[CpmArc].label

    algorithm
      .getActivityStats(this)
      .map(activityStats =>
        s"${baseLabel}\n${activityStats}"
      ).getOrElse(
        baseLabel
      )
  }

  override def styleClasses: Set[String] =
    super[ClassicRuntimeArc].styleClasses ++
      super[CpmArc].styleClasses

  override def weight: Weight =
    activity
      .map(_.duration)
      .getOrElse(0)
}
