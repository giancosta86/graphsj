package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.Algorithm
import info.gianlucacosta.graphsj.sdk.classic.ClassicScenario
import info.gianlucacosta.graphsj.sdk.scenarios.DirectedGraphScenario

object HamiltonScenario {
  val Name: String =
    "Hamiltonian cycles (HC)"
}

class HamiltonScenario
  extends ClassicScenario
    with DirectedGraphScenario {
  override val name: String =
    HamiltonScenario.Name

  override def createAlgorithm(): Algorithm =
    new HamiltonAlgorithm(verbose)

  override def createDesignController(): GraphCanvasController =
    new HamiltonDesignController

  override def createRuntimeController(): GraphCanvasController =
    new HamiltonRuntimeController
}
