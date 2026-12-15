package info.gianlucacosta.graphsj.sdk.classic.runtime

import info.gianlucacosta.eighthbridge.facets.{HasSelectedSettable, HasStyleClasses}
import info.gianlucacosta.eighthbridge.fx.VisualLink
import info.gianlucacosta.eighthbridge.fx.facets.HasHandlesSettable
import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithm

abstract class ClassicRuntimeLink(algorithm: ClassicAlgorithm)
  extends VisualLink
  with HasSelectedSettable
  with HasHandlesSettable
  with HasStyleClasses { //TODO! Should I also add LabelSettable and OptionalLabelCenterSettable, while changing other traits?
  override def styleClasses: Set[String] = {
    if (!algorithm.succeeded &&
      algorithm.hasInPartialSolution(this.asInstanceOf[algorithm.L])) {
      Set("partialSolution")
    } else if (algorithm.succeeded &&
      algorithm.hasInSolution(this.asInstanceOf[algorithm.L])) {
      Set("solution")
    } else
      Set()
  }
}
