package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.Algorithm
import info.gianlucacosta.graphsj.sdk.classic.ClassicScenario
import info.gianlucacosta.graphsj.sdk.scenarios.DirectedGraphScenario

object CpmScenario {
  val Name: String =
    "Task management (CPM)"

  private val StylesResourceUrl =
    getClass.getResource("CpmStyles.css")
}

class CpmScenario
  extends ClassicScenario
    with DirectedGraphScenario {
  override val name: String =
    CpmScenario.Name

  //TODO! This should probably be revised for enhanced ergonomy
  override def stylesheets: List[String] =
    super.stylesheets ++
      List(
        CpmScenario.StylesResourceUrl.toExternalForm
      )

  override def createAlgorithm(): Algorithm =
    new CpmAlgorithm(verbose)

  override def createDesignController(): GraphCanvasController =
    new CpmDesignController
}