package info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoapprox

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy}
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, Fail, GoOn, Succeed}
import info.gianlucacosta.helios.collections.CollectionsSmartFormat._

object TwoApprox {
  val StrategyName: String =
    "SST-based Two-Approx"
}

class TwoApprox extends TspStrategy {
  private var startVertex : V =
    _

  private var reversedTourVertexes: List[V] =
    Nil

  private var _tourEdges: Set[L] =
    Set()

  private def currentVertex: Option[V] =
    reversedTourVertexes.headOption


  private var treeEdges: Set[L] =
    _

  private var fringeByVertex: Map[V, List[V]] =
    Map()

  private var beforeMainSteps: Boolean =
    true

  override def handleInit(graph: G, console: OutputConsole, startVertex: V): TspAlgorithm#Outcome = {
    this.startVertex =
      startVertex

    reversedTourVertexes =
      List(startVertex)

    treeEdges =
      graph
        .getPrimSst(startVertex)
        .get

    console.writeln()
    console.writeln("Prim SST edges", treeEdges.toAnchorStrings(graph))
    console.writeln()

    fringeByVertex =
      treeEdges
        .flatMap(edge => {
          val anchorPair =
            graph
              .getAnchorPair(edge)
              .get

          List(
            anchorPair,
            anchorPair.swap
          )
        })
        .groupBy(_._1)
        .mapValues(values =>
          (
            values
            .map(_._2) - startVertex
          )
            .toList
            .sortBy(_.name)
        )

    GoOn()
  }

  override def handleMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome = {
    if (beforeMainSteps) {
      _tourEdges =
        Set()

      beforeMainSteps =
        false
    }

    getNextVertexAndEdge(graph) match {
      case Some((nextVertex, nextEdge)) =>
        reversedTourVertexes =
          nextVertex :: reversedTourVertexes

        _tourEdges +=
          nextEdge

        fringeByVertex =
          fringeByVertex.map {
            case (vertex, fringe) =>
              vertex -> fringe.remove(nextVertex)
          }

        GoOn()

      case None =>
        if (reversedTourVertexes.size == graph.vertexes.size) {
          //TODO! Use getMinLinkBetween instead of just the .head on .getLinksBetween, whenever possible
          graph
            .getMinLinkBetween(reversedTourVertexes.head, reversedTourVertexes.last) match {

            case Some(closingEdge) =>
              reversedTourVertexes =
                startVertex :: reversedTourVertexes

              _tourEdges +=
                closingEdge

              Succeed()

            case None =>
              Fail()
          }

        } else
          Fail()

    }
  }

  private def getNextVertexAndEdge(graph: G): Option[(V, L)] =
    currentVertex.flatMap(currentVertex =>
      reversedTourVertexes
        .iterator
        .flatMap(tourVertex =>
          fringeByVertex
            .getOrElse(tourVertex, Nil)
            .headOption
            .map(fringeVertex =>
              graph
                .getMinLinkBetween(currentVertex, fringeVertex)
                .map(edge =>
                  fringeVertex -> edge
                )
            )
        )
        .collectFirst {
          case Some((vertex, edge)) =>
            vertex -> edge
        }
    )

  override def tourVertexes: List[V] =
    reversedTourVertexes
      .reverse

  override def tourEdges: Set[L] = {
    if (beforeMainSteps)
      treeEdges
    else
      _tourEdges
  }
}
