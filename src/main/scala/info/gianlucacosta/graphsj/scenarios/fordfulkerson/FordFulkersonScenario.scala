package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.Algorithm
import info.gianlucacosta.graphsj.sdk.classic.ClassicScenario
import info.gianlucacosta.graphsj.sdk.scenarios.DirectedGraphScenario

object FordFulkersonScenario {
  val Name: String =
    "Ford-Fulkerson's max flow algorithm"
}

class FordFulkersonScenario
  extends ClassicScenario
  with DirectedGraphScenario {

  override val name: String =
    FordFulkersonScenario.Name

  override def createDesignController(): GraphCanvasController =
    new FordFulkersonDesignController

  override def createAlgorithm(): Algorithm =
    new FordFulkersonAlgorithm(verbose)
}
