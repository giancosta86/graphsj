package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex
import info.gianlucacosta.helios.maths.DoubleUtils._

class CpmRuntimeVertex(algorithm: CpmAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {
  override def label: String = {
    algorithm.getMinTime(this)
      .map(minTime => {
        val formattedMinTime =
          minTime.toSmartString

        algorithm.getMaxTime(this)
          .map(maxTime => {
            val formattedMaxTime =
              maxTime.toSmartString

            s"${name}\n[${formattedMinTime};${formattedMaxTime}]"
          })
          .getOrElse(
            s"${name} [${formattedMinTime}]"
          )
      })
      .getOrElse(name)
  }
}
