package info.gianlucacosta.graphsj.sdk

import info.gianlucacosta.eighthbridge.UndirectedGraph
import info.gianlucacosta.eighthbridge.fx.VisualEdge

trait UndirectedGraphScenario extends GraphMappingScenario {
  override type TDesignLink <:
    VisualEdge

  override type TAlgorithm <: Algorithm {
    type L <:
      VisualEdge
  }

  override def createDesignGraph(): TDesignGraph =
    new UndirectedGraph[TDesignVertex, TDesignLink]

  override protected def createEmptyRuntimeGraph(designGraph: TDesignGraph, algorithm: TAlgorithm): TAlgorithm#G =
    new UndirectedGraph[TAlgorithm#V, TAlgorithm#L]
      .asInstanceOf[TAlgorithm#G]
}
