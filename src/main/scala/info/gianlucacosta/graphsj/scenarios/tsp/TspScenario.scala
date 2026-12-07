package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.Algorithm
import info.gianlucacosta.graphsj.sdk.classic.ClassicScenario
import info.gianlucacosta.graphsj.sdk.scenarios.UndirectedGraphScenario

object TspScenario {
  val Name: String =
    "Traveling Salesman Problem (TSP)"
}

class TspScenario
  extends ClassicScenario
    with UndirectedGraphScenario {
  override val name: String =
    TspScenario.Name

  override def createAlgorithm(): Algorithm =
    new TspAlgorithm(verbose)

  override def createDesignController(): GraphCanvasController =
    new TspDesignController
}
