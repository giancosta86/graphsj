package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.DirectedGraphScenario
import info.gianlucacosta.graphsj.sdk.classic.ClassicScenario
import info.gianlucacosta.graphsj.sdk.classic.design.ClassicDesignVertex

object CpmScenario {
  val Name: String =
    "Task management (CPM)"

  private val StylesResourceUrl =
    getClass.getResource("CpmStyles.css")
}

class CpmScenario
  extends ClassicScenario
    with DirectedGraphScenario {
  override type TDesignVertex =
    ClassicDesignVertex

  override type TDesignLink =
    CpmDesignArc

  override type TAlgorithm =
    CpmAlgorithm

  override val name: String =
    CpmScenario.Name

  //TODO! This should probably be revised for enhanced ergonomy
  override def stylesheets: List[String] =
    super.stylesheets :+
      CpmScenario.StylesResourceUrl.toExternalForm

  override def createDesignController(): GraphCanvasController =
    new CpmDesignController

  override def createAlgorithm(): TAlgorithm =
    new CpmAlgorithm(verbose)

  override protected def createRuntimeVertex(designVertex: TDesignVertex, algorithm: TAlgorithm): TAlgorithm#V =
    new CpmRuntimeVertex(algorithm)

  override protected def createRuntimeLink(firstAnchor: TDesignVertex, secondAnchor: TDesignVertex, designLink: TDesignLink, algorithm: TAlgorithm): TAlgorithm#L =
    new CpmRuntimeArc(algorithm)
}