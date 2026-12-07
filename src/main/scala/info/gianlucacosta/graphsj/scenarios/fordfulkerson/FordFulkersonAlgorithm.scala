package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.eighthbridge.core.undirected.UndirectedAnchors
import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithmStepOutcome.OptionExtensions
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, ClassicAlgorithmStepOutcome, ClassicWeightedLink, Conclude, GoOn}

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

  private def capacityBetween(anchors: (V,V)): Weight =
    graph
      .getLinksBetween(anchors)
      .head
      .capacity

  private var tagsByVertex: Map[V, Tag] =
    Map()

  def getTag(vertex: V): Option[Tag] =
    tagsByVertex.get(vertex)

  private def isTagged(vertex: V): Boolean =
    tagsByVertex.contains(vertex)

  private var exploredVertexes: Set[V] =
    Set()

  def isExplored(vertex: V): Boolean =
    exploredVertexes.contains(vertex)

  private def getUpdatedFringe: List[V] =
    (tagsByVertex.keySet -- exploredVertexes)
      .toList
      .sortBy(_.name)

  private var augmentingPathVertexes: Set[V] =
    Set()

  private var absoluteFlowDelta: Weight =
    _

  private var flowDeltaByArc: Map[L, Weight] =
    Map()

  private def augmentingPathArcs: Set[L] =
    flowDeltaByArc.keySet

  private var _cutArcs: Set[L] =
    Set()

  def cutArcs: Set[L] =
    _cutArcs

  def maxFlow: Weight =
    cutArcs
      .toList
      .map(_.capacity)
      .sum

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new FordFulkersonRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeArc(this) with ClassicWeightedLink

  override protected def onInit(): Outcome = {
    askForStartAndStopVertex().mapToOutcome {
      case (startVertex, stopVertex) =>
        this.startVertex =
          startVertex

        this.stopVertex =
          stopVertex

        GoOn()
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

  private def updateLabels(): Outcome = {
    augmentingPathVertexes =
      Set()

    flowDeltaByArc =
      Map()

    tagsByVertex =
      Map(
        startVertex ->
          Plus(startVertex, Weight.PositiveInfinity)
      )

    exploredVertexes =
      Set()

    var fringe: List[V] =
      getUpdatedFringe

    while (fringe.nonEmpty && !isTagged(stopVertex)) {
      val currentVertex =
        fringe.head

      val currentDelta =
        tagsByVertex(currentVertex).delta

      graph
        .getSuccessors(currentVertex)
        .filter(!isTagged(_))
        .foreach(successor => {
          val anchors =
            currentVertex -> successor

          val currentFlow =
            flowBetween(anchors)

          val currentCapacity =
            capacityBetween(anchors)

          if (currentFlow < currentCapacity) {
            tagsByVertex +=
              successor ->
                Plus(
                  currentVertex,
                  Math.min(
                    currentDelta,
                    currentCapacity - currentFlow
                  )
                )
          }
        })

      graph
        .getPredecessors(currentVertex)
        .filter(!isTagged(_))
        .foreach(predecessor => {
          val anchors =
            predecessor -> currentVertex

          val currentFlow =
            flowBetween(anchors)

          if (currentFlow > 0) {
            tagsByVertex +=
              predecessor ->
                Minus(
                  currentVertex,
                  Math.min(
                    currentDelta,
                    currentFlow
                  )
                )
          }
        })

      exploredVertexes +=
        currentVertex

      fringe =
        getUpdatedFringe
    }

    if (isTagged(stopVertex))
      GoOn()
    else
      Conclude()
  }

  private def findAugmentingPaths(): Outcome = {
    absoluteFlowDelta =
      tagsByVertex(stopVertex).delta

    var currentVertex =
      stopVertex

    def currentTag: Tag =
      tagsByVertex(currentVertex)

    do {
      val nextVertex =
        currentTag.vertex

      val (currentAnchors, currentFlowDelta) =
        currentTag match {
          case _: Plus =>
            (
              nextVertex -> currentVertex,
              absoluteFlowDelta
            )

          case _: Minus =>
            (
              currentVertex -> nextVertex,
              -absoluteFlowDelta
            )
        }

      val currentArc =
        graph
          .getLinksBetween(currentAnchors)
          .head

      augmentingPathVertexes +=
        currentVertex

      flowDeltaByArc +=
        currentArc -> currentFlowDelta

      currentVertex =
        nextVertex
    } while (currentVertex != startVertex)

    augmentingPathVertexes +=
      startVertex

    GoOn()
  }

  private def updateFlow(): Outcome = {
    val updatedLinks: List[L] =
      flowDeltaByArc
        .map {
          case (arc, flowDelta) =>
            arc.setWeight(
              arc.weight + flowDelta
            )
        }
        .toList

    val updatedGraph =
      graph.updateLinks(updatedLinks:_*)

    GoOn(updatedGraph)
  }

  override protected def printAfterMainStep(): Unit = {
    stepIndex % 3 match {
      case 1 =>
        console.writeln("The vertex labels have been updated.")

      case 2 =>
        console.writeln(
          "Absolute flow delta",
          absoluteFlowDelta
        )

        console.writeln()

        console.writeln(
          "Augmenting path vertexes",
          augmentingPathVertexes.sortedNames
        )

        console.writeln()

        console.writeln(
          "Augmenting path arcs",
          augmentingPathArcs.toAnchorStrings(graph)
        )

      case 0 =>
        console.writeln("The flows of the arcs in the augmenting path have been updated.")
    }

    super.printAfterMainStep()
  }

  override protected def onConclusion(): Unit = {
    _cutArcs =
      graph
        .links
        .filter(arc => {
          val (source, target) =
            graph.getAnchorPair(arc).get

          isTagged(source) && !isTagged(target)
        })
  }

  override protected def printConclusion(): Unit = {
    console.writeln(
      "Cut arcs",
      cutArcs.toAnchorStrings(graph)
    )

    console.writeln()

    console.writeln("Max flow", maxFlow)
  }

  override def hasInPartialSolution(vertex: V): Boolean =
    augmentingPathVertexes.contains(vertex)

  override def hasInPartialSolution(link: L): Boolean =
    augmentingPathArcs.contains(link)

  override def hasInConclusion(vertex: V): Boolean =
    isTagged(vertex)

  override def hasInConclusion(link: ClassicRuntimeArc with ClassicWeightedLink): Boolean =
    cutArcs.contains(link)
}
