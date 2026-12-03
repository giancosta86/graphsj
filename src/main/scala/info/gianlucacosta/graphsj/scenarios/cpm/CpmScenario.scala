package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.Algorithm
import info.gianlucacosta.graphsj.sdk.classic.ClassicScenario
import info.gianlucacosta.graphsj.sdk.scenarios.{DirectedGraphScenario}

object CpmScenario {
  val Name: String =
    "Task management (CPM)"
}

class CpmScenario
  extends ClassicScenario
    with DirectedGraphScenario {
  override val name: String =
    CpmScenario.Name

  override def createAlgorithm(): Algorithm =
    new CpmAlgorithm(verbose)

  override def createDesignController(): GraphCanvasController =
    new CpmDesignController
}