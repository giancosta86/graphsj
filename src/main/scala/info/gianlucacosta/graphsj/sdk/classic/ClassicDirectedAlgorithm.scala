package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.eighthbridge.core.DirectedGraph
import info.gianlucacosta.graphsj.sdk.classic.design.ClassicDesignArc
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc

abstract class ClassicDirectedAlgorithm(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignL <:
    ClassicDesignArc

  override type L <:
    ClassicRuntimeArc

  override protected def createTargetGraph(designGraph: DesignG): G =
    new DirectedGraph[V, L]
}
