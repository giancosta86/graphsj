package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.eighthbridge.core.UndirectedGraph
import info.gianlucacosta.graphsj.sdk.classic.design.ClassicDesignEdge
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeEdge

abstract class ClassicUndirectedAlgorithm(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignL <:
    ClassicDesignEdge

  override type L <:
    ClassicRuntimeEdge

  override protected def createTargetGraph(designGraph: DesignG): G =
    new UndirectedGraph[V, L]
}
