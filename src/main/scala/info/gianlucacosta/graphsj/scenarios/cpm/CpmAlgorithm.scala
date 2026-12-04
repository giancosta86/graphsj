package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, Conclude, GoOn}
import info.gianlucacosta.graphsj.sdk.classic.design.ClassicDesignVertex
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc

class CpmAlgorithm(verbose: Boolean)
  extends ClassicAlgorithm(verbose)
{
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    CpmDesignArc

  override type V =
    CpmRuntimeVertex

  override type L =
    CpmRuntimeArc

  private var sortedVertexes: List[V] =
    Nil

  private var _minTimeByVertex: Map[V, Weight] =
    Map()

  def getMinTime(vertex: V): Option[Weight] =
    _minTimeByVertex.get(vertex)

  private var _maxTimeByVertex: Map[V, Weight] =
    Map()

  def getMaxTime(vertex: V): Option[Weight] =
    _maxTimeByVertex.get(vertex)

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new CpmRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new CpmRuntimeArc(this)

  override protected def checkRequirements(): Unit = {
    super.checkRequirements()

    require(
      graph.rootVertexes.size == 1,
      "There must be exactly one root vertex in the graph!"
    )

    require(
      graph.leafVertexes.size == 1,
      "There must be exactly one leaf vertex in the graph!"
    )
  }

  override protected def onInit(): Outcome = {
    val (indexedGraph, reversedSortedVertexes) =
      graph.fold((graph, List[V]())) {
        case ((cumulatedGraph, cumulatedReversedVertexes), vertex) =>
          val currentIndex =
            cumulatedReversedVertexes.size

          val updatedVertex =
            vertex.setName(currentIndex.toString)

          val updatedGraph =
            cumulatedGraph
              .updateVertex(updatedVertex)

          (
            updatedGraph,
            updatedVertex::cumulatedReversedVertexes
          )
      }
        .get

    sortedVertexes =
      reversedSortedVertexes.reverse

    GoOn(indexedGraph)
  }

  override protected def onMainStep(): Outcome =
    stepIndex match {
      case 1 =>
        computeMinTimes()
        GoOn()

      case 2 =>
        computeMaxTimes()
        Conclude()
    }

  private def computeMinTimes(): Unit = {
    _minTimeByVertex =
      Map(sortedVertexes.head -> 0)

    sortedVertexes
      .drop(1)
      .foreach(currentVertex => {
        val tMin: Weight =
          graph
            .getPredecessors(currentVertex)
            .map(predecessor =>
              _minTimeByVertex(predecessor) +
                graph.getMinWeightBetween(predecessor, currentVertex)
            )
            .min

        _minTimeByVertex +=
          currentVertex -> tMin
      })
  }

  private def computeMaxTimes(): Unit = {
    val lastVertex =
      sortedVertexes.last

    _maxTimeByVertex =
      Map(
        lastVertex ->
          _minTimeByVertex(lastVertex)
      )

    sortedVertexes
      .reverse
      .drop(1)
      .foreach(currentVertex => {
        val tMax: Weight =
          graph
            .getSuccessors(currentVertex)
            .map(successor =>
              _maxTimeByVertex(successor) -
                graph.getMinWeightBetween(currentVertex, successor)
            )
            .min

        _maxTimeByVertex +=
          currentVertex -> tMax
      })
  }
}
