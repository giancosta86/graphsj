package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex
import info.gianlucacosta.helios.mathutils.Numbers

class CpmRuntimeVertex(algorithm: CpmAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {
  override def label: String = {
    algorithm.getMinTime(this)
      .map(minTime => {
        algorithm.getMaxTime(this)
          .map(maxTime =>
            s"${name} [${Numbers.smartString(minTime)};${Numbers.smartString(maxTime)}]"
          )
          .getOrElse(
            s"${name} [${Numbers.smartString(minTime)}]"
          )
      })
      .getOrElse(name)
  }
}
