package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.DirectedGraphScenario
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc
import info.gianlucacosta.graphsj.sdk.classic.{ClassicScenario, ClassicWeightedLink}

object FordFulkersonScenario {
  val Name: String =
    "Ford-Fulkerson's max flow algorithm"
}

class FordFulkersonScenario
  extends ClassicScenario
  with DirectedGraphScenario {
  override type TDesignVertex =
    ClassicDesignVertex

  override type TDesignLink =
    ClassicDesignArc with ClassicWeightedLink

  override type TAlgorithm =
    FordFulkersonAlgorithm

  override val name: String =
    FordFulkersonScenario.Name

  override def createDesignController(): GraphCanvasController =
    new FordFulkersonDesignController

  override def createAlgorithm(): TAlgorithm =
    new FordFulkersonAlgorithm(verbose)

  override protected def createRuntimeVertex(designVertex: TDesignVertex, algorithm: TAlgorithm): TAlgorithm#V =
    new FordFulkersonRuntimeVertex(algorithm)

  override protected def createRuntimeLink(firstAnchor: TDesignVertex, secondAnchor: TDesignVertex, designLink: TDesignLink, algorithm: TAlgorithm): TAlgorithm#L =
    new ClassicRuntimeArc(algorithm) with ClassicWeightedLink
}
