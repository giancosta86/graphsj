package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.UndirectedGraphScenario
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.{ClassicScenario, ClassicWeightedLink}

object TspScenario {
  val Name: String =
    "Traveling Salesman Problem (TSP)"
}

class TspScenario
  extends ClassicScenario
    with UndirectedGraphScenario {
  override type TDesignVertex =
    ClassicDesignVertex

  override type TDesignLink =
    ClassicDesignEdge with ClassicWeightedLink

  override type TAlgorithm =
    TspAlgorithm

  override val name: String =
    TspScenario.Name

  override def createAlgorithm(): TAlgorithm =
    new TspAlgorithm(verbose)

  override def createDesignController(): GraphCanvasController =
    new TspDesignController

  override protected def createRuntimeVertex(designVertex: TDesignVertex, algorithm: TAlgorithm): TAlgorithm#V =
    new TspRuntimeVertex(algorithm)

  override protected def createRuntimeLink(firstAnchor: TDesignVertex, secondAnchor: TDesignVertex, designLink: TDesignLink, algorithm: TAlgorithm): TAlgorithm#L =
    new TspRuntimeEdge(algorithm)
}
