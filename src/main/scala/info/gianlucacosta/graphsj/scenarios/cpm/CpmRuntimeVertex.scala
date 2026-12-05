package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex
import info.gianlucacosta.helios.mathutils.Numbers

class CpmRuntimeVertex(algorithm: CpmAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {
  override def label: String = {
    algorithm.getMinTime(this)
      .map(minTime => {
        val formattedMinTime =
          Numbers.smartString(minTime)

        algorithm.getMaxTime(this)
          .map(maxTime => {
            val formattedMaxTime =
              Numbers.smartString(maxTime)

            s"${name} [${formattedMinTime};${formattedMaxTime}]"
          })
          .getOrElse(
            s"${name} [${formattedMinTime}]"
          )
      })
      .getOrElse(name)
  }
}
