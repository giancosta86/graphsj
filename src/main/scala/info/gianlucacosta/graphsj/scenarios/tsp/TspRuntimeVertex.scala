package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex

class TspRuntimeVertex(algorithm: TspAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {

  override def label: String =
    algorithm.getLabel(this)
}
