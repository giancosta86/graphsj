package info.gianlucacosta.graphsj.sdk.classic.runtime

import info.gianlucacosta.eighthbridge.core.facets.{HasLabel, HasNameSettable, HasSelectedSettable, HasStyleClasses}
import info.gianlucacosta.eighthbridge.fx.VisualVertex
import info.gianlucacosta.eighthbridge.fx.facets.HasCenterSettable
import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithm

abstract class ClassicRuntimeVertex(algorithm: ClassicAlgorithm)
  extends VisualVertex
    with HasCenterSettable
    with HasSelectedSettable
    with HasNameSettable
    with HasLabel
    with HasStyleClasses {

  override def styleClasses: Set[String] = {
    if (!algorithm.succeeded &&
      algorithm.hasInPartialSolution(this.asInstanceOf[algorithm.V])) {
      Set("partialSolution")
    } else if (algorithm.succeeded &&
      algorithm.hasInSolution(this.asInstanceOf[algorithm.V])) {
      Set("solution")
    } else
      Set()
  }
}

