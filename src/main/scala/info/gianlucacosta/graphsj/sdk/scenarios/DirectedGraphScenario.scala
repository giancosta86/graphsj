package info.gianlucacosta.graphsj.sdk.scenarios

import info.gianlucacosta.eighthbridge.{DirectedGraph, Graph, UndirectedGraph}
import info.gianlucacosta.eighthbridge.fx.{VisualArc, VisualGraph, VisualVertex}
import info.gianlucacosta.graphsj.sdk.Scenario

trait DirectedGraphScenario extends Scenario {
  override def createDesignGraph(): VisualGraph =
    new DirectedGraph[VisualVertex, VisualArc]
}
