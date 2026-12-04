package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex

class CpmRuntimeVertex(algorithm: CpmAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {
  override def label: String =
    name
}
