package info.gianlucacosta.graphsj.scenarios.prim

import info.gianlucacosta.eighthbridge.facets.Weight
import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithmStepOutcome.OptionExtensions
import info.gianlucacosta.graphsj.sdk.classic._
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeEdge

import scala.language.implicitConversions

class PrimAlgorithm(verbose: Boolean) extends ClassicUndirectedAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignEdge with ClassicWeightedLink

  override type V =
    PrimRuntimeVertex

  override type L =
    ClassicRuntimeEdge with ClassicWeightedLink

  private var treeVertexes: Set[V] =
    Set()

  private var treeEdges: Set[L] =
    Set()

  def treeWeight: Weight =
    treeEdges.totalWeight

  private var fringe: List[V] =
    Nil

  private var _closestTreeVertexByVertex: Map[V, V] =
    Map()

  def closestTreeVertexByVertex: Map[V, V] =
    _closestTreeVertexByVertex

  private var _minDistanceFromTreeByVertex: Map[V, Weight] =
    Map()

  def minDistanceFromTreeByVertex: Map[V, Weight] =
    _minDistanceFromTreeByVertex

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new PrimRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeEdge(this) with ClassicWeightedLink

  override protected def handleInit(): Outcome =
    askForStartVertex()
      .mapToOutcome(startVertex => {
        treeVertexes =
          Set(startVertex)

        fringe = (graph.vertexes - startVertex)
          .toList
          .sortBy(_.name)

        _closestTreeVertexByVertex =
          fringe
            .map(_ -> startVertex)
            .toMap

        _minDistanceFromTreeByVertex =
          fringe
            .map(vertex =>
              vertex -> graph.getMinWeightBetween(vertex, startVertex)
            )
            .toMap

        GoOn()
      })

  override protected def handleMainStep(): Outcome = {
    val (nextTreeVertex, nextTreeEdge) =
      fringe
        .map(vertex => {
          val closestTreeVertex =
            _closestTreeVertexByVertex(vertex)

          graph.getMinLinkBetween(vertex, closestTreeVertex)
            .map(vertex -> _)
        })
        .collect {
          case Some((vertex, bestEdge)) =>
            (vertex, bestEdge)
        }
        .minBy(_._2.weight)

    console.writeln()
    console.writeln(
      "Next tree vertex",
      nextTreeVertex.name
    )
    console.writeln()

    treeVertexes +=
      nextTreeVertex

    treeEdges +=
      nextTreeEdge

    fringe =
      fringe.remove(nextTreeVertex)

    fringe.foreach(vertex => {
      val minDistanceFromNextTreeVertex =
        graph.getMinWeightBetween(vertex, nextTreeVertex)

      if (minDistanceFromNextTreeVertex < _minDistanceFromTreeByVertex(vertex)) {
        _closestTreeVertexByVertex +=
          vertex -> nextTreeVertex

        _minDistanceFromTreeByVertex +=
          vertex -> minDistanceFromNextTreeVertex
      }
    })

    if (fringe.isEmpty) {
      Succeed()
    } else {
      printStepEnd()

      console.writeln(
        "Fringe",
        fringe.map(_.name)
      )

      console.writeln()

      printSnapshot()

      if (verbose) {
        printVertexLabels()
      }

      GoOn()
    }
  }

  private def printSnapshot(): Unit = {
    console.writeln(
      "Tree vertexes",
      treeVertexes.sortedNames
    )

    console.writeln()

    console.writeln(
      "Tree edges",
      treeEdges.toAnchorStrings(graph)
    )

    console.writeln()

    console.writeln(
      "Tree weight",
      treeWeight
    )
  }

  override protected def onSuccess(): Unit = {
    super.onSuccess()

    printSnapshot()
  }

  override def hasInPartialSolution(vertex: V): Boolean =
    treeVertexes.contains(vertex)

  override def hasInPartialSolution(link: L): Boolean =
    treeEdges.contains(link)
}
