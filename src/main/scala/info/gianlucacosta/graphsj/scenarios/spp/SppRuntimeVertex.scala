package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex
import info.gianlucacosta.helios.maths.DoubleUtils._

class SppRuntimeVertex(algorithm: SppAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {
  override def label: String = {
    algorithm
      .pathLengthByVertex
      .get(this)
      .map(pathLength =>
        algorithm
          .closestPathVertexByVertex
          .get(this)
          .map(closestPathVertex =>
            s"${name} [${closestPathVertex.name};${pathLength.toSmartString}]"
          )
          .getOrElse(
            s"${name} [ø;${pathLength.toSmartString}]"
          )
      )
      .getOrElse(name)
  }
}
