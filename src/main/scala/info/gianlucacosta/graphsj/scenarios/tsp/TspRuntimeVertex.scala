package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex
import info.gianlucacosta.helios.mathutils.Numbers

class TspRuntimeVertex(algorithm: TspAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {

  //TODO! Update the label!
  override def label: String =
    name
}
