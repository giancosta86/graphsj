package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.{HasLabelSettable, HasWeight, Weight}
import info.gianlucacosta.eighthbridge.fx.facets.HasOptionalCustomLabelCenterSettable
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc

class CpmRuntimeArc(algorithm: CpmAlgorithm)
  extends ClassicRuntimeArc(algorithm)
  with HasOptionalActivitySettable
  with HasWeight
  with HasLabelSettable
  with HasOptionalCustomLabelCenterSettable {
  override def weight: Weight =
    activity
      .map(_.duration)
      .getOrElse(0)
}
