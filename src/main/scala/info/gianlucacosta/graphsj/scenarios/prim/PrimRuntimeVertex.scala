package info.gianlucacosta.graphsj.scenarios.prim

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex
import info.gianlucacosta.helios.maths.DoubleUtils._

class PrimRuntimeVertex(algorithm: PrimAlgorithm)
  extends ClassicRuntimeVertex(algorithm) {
  override def label: String = {
    algorithm.closestTreeVertexByVertex
      .get(this)
      .map(closestTreeVertex => {
        val minDistanceFromTree =
          algorithm.minDistanceFromTreeByVertex(this)

        s"${name}\n[${closestTreeVertex.name};${minDistanceFromTree.toSmartString}]"
      })
      .getOrElse(name)
  }
}
