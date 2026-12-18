package info.gianlucacosta.graphsj.sdk.scenarios

import info.gianlucacosta.eighthbridge.{Graph, UndirectedGraph}
import info.gianlucacosta.eighthbridge.fx.{VisualEdge, VisualGraph, VisualVertex}
import info.gianlucacosta.graphsj.sdk.Scenario

trait UndirectedGraphScenario extends Scenario {
  override def createDesignGraph(): VisualGraph =
    new UndirectedGraph[VisualVertex, VisualEdge]
}
