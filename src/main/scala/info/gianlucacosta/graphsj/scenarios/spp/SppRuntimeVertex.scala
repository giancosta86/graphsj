package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex
import info.gianlucacosta.helios.maths.DoubleUtils._

class SppRuntimeVertex(algorithm: SppAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {
  override def label: String = {
    algorithm
      .pathLengthByVertex
      .get(this)
      .map(pathLength => {
        val closestPathVertexName =
          algorithm
            .closestPathVertexByVertex
            .get(this)
            .map(_.name)
            .getOrElse("ø")

        s"${name}\n[${closestPathVertexName};${pathLength.toSmartString}]"
      })
      .getOrElse(name)
  }
}
