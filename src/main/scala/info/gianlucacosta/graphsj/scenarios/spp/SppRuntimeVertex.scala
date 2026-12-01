package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.graphsj.scenarios.classic.runtime.ClassicRuntimeVertex
import info.gianlucacosta.helios.mathutils.Numbers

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
            s"${name} [${closestPathVertex.name};${Numbers.smartString(pathLength)}]"
          )
          .getOrElse(
            s"${name} [ø;${Numbers.smartString(pathLength)}]"
          )
      )
      .getOrElse(name)
  }
}
