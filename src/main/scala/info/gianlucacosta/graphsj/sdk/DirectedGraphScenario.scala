package info.gianlucacosta.graphsj.sdk

import info.gianlucacosta.eighthbridge.DirectedGraph
import info.gianlucacosta.eighthbridge.fx.VisualArc

trait DirectedGraphScenario extends GraphMappingScenario {
  override type TDesignLink <:
    VisualArc

  override type TAlgorithm <: Algorithm {
    type L <:
      VisualArc
  }

  override def createDesignGraph(): TDesignGraph =
    new DirectedGraph[TDesignVertex, TDesignLink]

  override protected def createEmptyRuntimeGraph(designGraph: TDesignGraph, algorithm: TAlgorithm): TAlgorithm#G =
    new DirectedGraph[TAlgorithm#V, TAlgorithm#L]
      .asInstanceOf[TAlgorithm#G]
}
