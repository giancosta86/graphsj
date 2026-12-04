package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.{HasWeight, Weight}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc

class CpmRuntimeArc(algorithm: CpmAlgorithm)
  extends ClassicRuntimeArc(algorithm)
  with CpmArc
  with HasWeight {
  override def weight: Weight =
    activity
      .map(_.duration)
      .getOrElse(0)
}
