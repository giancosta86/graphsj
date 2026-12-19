package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.DirectedGraphScenario
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc
import info.gianlucacosta.graphsj.sdk.classic.{ClassicScenario, ClassicWeightedLink}

object SppScenario {
  val Name: String =
    "Dijkstra's Shortest Path Problem (SPP)"
}

class SppScenario
  extends ClassicScenario
    with DirectedGraphScenario {
  override type TDesignVertex =
    ClassicDesignVertex

  override type TDesignLink =
    ClassicDesignArc with ClassicWeightedLink

  override type TAlgorithm =
    SppAlgorithm

  override val name: String =
    SppScenario.Name

  override def createAlgorithm(): TAlgorithm =
    new SppAlgorithm(verbose)

  override protected def createRuntimeVertex(designVertex: TDesignVertex, algorithm: TAlgorithm): TAlgorithm#V =
    new SppRuntimeVertex(algorithm)

  override protected def createRuntimeLink(firstAnchor: TDesignVertex, secondAnchor: TDesignVertex, designLink: TDesignLink, algorithm: TAlgorithm): TAlgorithm#L =
    new ClassicRuntimeArc(algorithm) with ClassicWeightedLink

  override def createDesignController(): GraphCanvasController =
    new SppDesignController
}
