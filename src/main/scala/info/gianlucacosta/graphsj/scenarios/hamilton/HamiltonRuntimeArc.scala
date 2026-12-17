package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc

class HamiltonRuntimeArc(algorithm: HamiltonAlgorithm)
  extends ClassicRuntimeArc(algorithm) {
  override def styleClasses: Set[String] = {
    val hamiltonClasses =
      if (algorithm.isActive(this)) {
        Set()
      } else
        Set("discarded")

    super.styleClasses ++
      hamiltonClasses
  }
}
