package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.scenarios.classic.ClassicScenario
import info.gianlucacosta.graphsj.sdk.Algorithm
import info.gianlucacosta.graphsj.sdk.scenarios.DirectedGraphScenario

object SppScenario {
  val Name: String =
    "Dijkstra's Shortest Path Problem (SPP)"
}

class SppScenario
  extends ClassicScenario
    with DirectedGraphScenario {
  override val name: String =
    SppScenario.Name

  override def createAlgorithm(): Algorithm =
    new SppAlgorithm(verbose)

  override def createDesignController(): GraphCanvasController =
    new SppDesignController
}
