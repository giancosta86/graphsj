package info.gianlucacosta.graphsj.scenarios.prim

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.graphsj.sdk.UndirectedGraphScenario
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeEdge
import info.gianlucacosta.graphsj.sdk.classic.{ClassicScenario, ClassicWeightedLink}

object PrimScenario {
  val Name: String =
    "Prim's Shortest Spanning Tree (SST)"
}

class PrimScenario
  extends ClassicScenario
  with UndirectedGraphScenario {
  override type TDesignVertex =
    ClassicDesignVertex

  override type TDesignLink =
    ClassicDesignEdge with ClassicWeightedLink

  override type TAlgorithm =
    PrimAlgorithm

  override val name: String =
    PrimScenario.Name

  override def createDesignController(): GraphCanvasController =
    new PrimDesignController

  override def createAlgorithm(): TAlgorithm =
    new PrimAlgorithm(verbose)

  override protected def createRuntimeVertex(designVertex: TDesignVertex, algorithm: TAlgorithm): TAlgorithm#V =
    new PrimRuntimeVertex(algorithm)

  override protected def createRuntimeLink(firstAnchor: TDesignVertex, secondAnchor: TDesignVertex, designLink: TDesignLink, algorithm: TAlgorithm): TAlgorithm#L =
    new ClassicRuntimeEdge(algorithm) with ClassicWeightedLink
}
