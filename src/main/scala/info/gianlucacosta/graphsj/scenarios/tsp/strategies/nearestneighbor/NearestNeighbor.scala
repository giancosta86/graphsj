package info.gianlucacosta.graphsj.scenarios.tsp.strategies.nearestneighbor

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy}
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, Conclude, GoOn}

object NearestNeighbor {
  val StrategyName: String =
    "Nearest neighbor (NN)"
}

class NearestNeighbor extends TspStrategy {
  private var neighborsByVertex: Map[V, Set[V]] =
    Map()

  private var reversedTourVertexes: List[V] =
    Nil

  private var reversedTourEdges: List[L] =
    Nil

  def fringeByVertex(vertex: V): List[V] =
    (neighborsByVertex(vertex) -- reversedTourVertexes)
      .toList
      .sortBy(_.name)

  private var startVertex: V =
    _

  private var currentVertex: V =
    _

  override def onInit(graph: G, console: OutputConsole, startVertex: V): TspAlgorithm#Outcome = {
    neighborsByVertex =
      graph.neighborsByVertex

    reversedTourVertexes =
      List(startVertex)

    this.startVertex =
      startVertex

    currentVertex =
      startVertex

    GoOn()
  }

  override def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome = {
    if (reversedTourVertexes.size == graph.vertexes.size) {
      val closingEdge =
        graph.getMinLinkBetween(currentVertex, startVertex)

      closingEdge match {
        case Some(closingEdge) =>
          reversedTourVertexes =
            startVertex :: reversedTourVertexes

          reversedTourEdges =
            closingEdge :: reversedTourEdges

          Conclude()

        case None =>
          console.writeln("** NO TOUR COULD BE FOUND **")
          console.writeln()

          Cancel()
      }
    } else {

      fringeByVertex(currentVertex)
        .map(neighbor =>
          neighbor -> graph.getMinLinkBetween(
            currentVertex,
            neighbor
          ).get
        )
        .sortBy(_._2.weight)
        .headOption match {
        case Some((nearestNeighbor, shortestEdge)) =>
          reversedTourVertexes =
            nearestNeighbor :: reversedTourVertexes

          reversedTourEdges =
            shortestEdge :: reversedTourEdges

          currentVertex =
            nearestNeighbor

          GoOn()

        case None =>
          console.writeln("*** NO MORE EDGES CAN BE PROCESSED ***")

          Cancel()
      }
    }
  }

  override def tourVertexes: List[V] =
    reversedTourVertexes
      .reverse

  override def tourEdges: List[L] =
    reversedTourEdges
      .reverse
}
