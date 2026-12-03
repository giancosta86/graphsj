package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.eighthbridge.core.undirected.UndirectedAnchors
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, ClassicAlgorithmStepOutcome, ClassicWeightedLink, GoOn}

class FordFulkersonAlgorithm(verbose: Boolean)
  extends ClassicAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignArc with ClassicWeightedLink

  override type V =
    FordFulkersonRuntimeVertex

  override type L =
    ClassicRuntimeArc with ClassicWeightedLink

  private var startVertex: V =
    _

  private var stopVertex: V =
    _

  private def flowBetween(anchors: (V,V)): Weight =
    graph
      .getLinksBetween(anchors)
      .head
      .weight

  private var exploredVertexes: Set[V] =
    Set()

  def isExplored(vertex: V): Boolean =
    exploredVertexes.contains(vertex)

  private var tagsByVertex: Map[V, Tag] =
    Map()

  def getTag(vertex: V): Option[Tag] =
    tagsByVertex.get(vertex)

  private def isTagged(vertex: V): Boolean =
    tagsByVertex.contains(vertex)

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new FordFulkersonRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeArc(this) with ClassicWeightedLink

  override protected def onInit(): Outcome = {
    askForStartAndStopVertex() match {
      case Some((startVertex, stopVertex)) =>
        this.startVertex =
          startVertex

        this.stopVertex =
          stopVertex

        tagsByVertex =
          Map(
            startVertex -> Plus(startVertex, Weight.PositiveInfinity)
          )

        GoOn()

      case None =>
        Cancel()
    }
  }

  override protected def onMainStep(): Outcome = {
    stepIndex % 3 match {
      case 1 =>
        updateLabels()

      case 2 =>
        findAugmentingPaths()

      case 0 =>
        updateFlow()
    }
  }

  private def updateLabels(): Outcome =
    GoOn()

  private def findAugmentingPaths(): Outcome = {
    GoOn()
  }

  private def updateFlow(): Outcome = {
    GoOn()
  }
}
