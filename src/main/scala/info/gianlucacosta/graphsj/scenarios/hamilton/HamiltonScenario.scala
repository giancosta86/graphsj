package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.DirectedGraphScenario
import info.gianlucacosta.graphsj.sdk.classic.ClassicScenario
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}

object HamiltonScenario {
  val Name: String =
    "Hamiltonian circuits (HC)"

  private val StylesResourceUrl =
    getClass.getResource("HamiltonStyles.css")
}

class HamiltonScenario
  extends ClassicScenario
    with DirectedGraphScenario {
  override type TDesignVertex =
    ClassicDesignVertex

  override type TDesignLink =
    ClassicDesignArc

  override type TAlgorithm =
    HamiltonAlgorithm

  override val name: String =
    HamiltonScenario.Name

  override def stylesheets: List[String] =
      super.stylesheets :+
        HamiltonScenario.StylesResourceUrl.toExternalForm

  override def createAlgorithm(): TAlgorithm =
    new HamiltonAlgorithm(verbose)

  override protected def createRuntimeVertex(designVertex: TDesignVertex, algorithm: TAlgorithm): TAlgorithm#V =
    new HamiltonRuntimeVertex(algorithm)

  override protected def createRuntimeLink(firstAnchor: TDesignVertex, secondAnchor: TDesignVertex, designLink: TDesignLink, algorithm: TAlgorithm): TAlgorithm#L =
    new HamiltonRuntimeArc(algorithm)

  override def createDesignController(): GraphCanvasController =
    new HamiltonDesignController

  override def createRuntimeController(): GraphCanvasController =
    new HamiltonRuntimeController
}
