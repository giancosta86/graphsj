package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc

class HamiltonRuntimeArc(algorithm: HamiltonAlgorithm)
  extends ClassicRuntimeArc(algorithm) {
  override def styleClasses: Set[String] = {
    val hamiltonClasses =
      if (algorithm.isDiscarded(this)) {
        Set("discarded")
      } else
        Set()

    super.styleClasses ++
      hamiltonClasses
  }
}
