package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex

class HamiltonRuntimeVertex(algorithm: HamiltonAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {

  override def label: String =
    name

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
