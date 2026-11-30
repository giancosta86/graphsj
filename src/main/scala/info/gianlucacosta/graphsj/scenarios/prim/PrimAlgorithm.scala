package info.gianlucacosta.graphsj.scenarios.prim

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.scenarios.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.graphsj.scenarios.classic.runtime.ClassicRuntimeEdge
import info.gianlucacosta.graphsj.scenarios.classic.{Cancel, ClassicAlgorithm, ClassicAlgorithmStepOutcome, ClassicWeightedLink, Conclude, GoOn}
import info.gianlucacosta.graphsj.sdk.OutputConsole

import scala.language.implicitConversions

class PrimAlgorithm(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignEdge with ClassicWeightedLink

  override type V =
    PrimRuntimeVertex

  override type L =
    ClassicRuntimeEdge with ClassicWeightedLink

  var treeVertexes: Set[V] =
    Set()

  var treeEdges: Set[L] =
    Set()

  def treeWeight: Weight =
    treeEdges.totalWeight

  private var fringe: List[V] =
    _

  var closestTreeVertexByVertex: Map[V, V] =
    Map()

  var minDistanceFromTreeByVertex: Map[V, Weight] =
    Map()

  private var nextTreeVertex: V = _

  override protected def createRuntimeVertex(designVertex: DesignV): PrimRuntimeVertex =
    new PrimRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeEdge(this) with ClassicWeightedLink

  override protected def onInit(graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
    askForStartVertex(graph) match {
      case Some(startVertex) =>
        treeVertexes =
          Set(startVertex)

        treeEdges =
          Set()

        fringe = (graph.vertexes - startVertex)
          .toList
          .sortBy(_.name)

        closestTreeVertexByVertex =
          fringe
            .map(_ -> startVertex)
            .toMap

        minDistanceFromTreeByVertex =
          fringe
            .map(vertex =>
              vertex -> graph.getMinWeightBetween(vertex, startVertex)
            )
            .toMap

        GoOn(graph)
      case None =>
        Cancel(graph)
    }
  }

  override protected def printLegend(graph: G, console: OutputConsole): Unit = {
    console.writeln(
      "V",
      "The graph vertexes"
    )

    console.writeln(
      "W",
      "Vertexes belonging to the tree in the current step"
    )

    console.writeln(
      "E",
      "Edges belonging to the tree in the current step"
    )

    console.writeln(
      "Vbar",
      "Vertex added to the tree in the current step"
    )
  }

  protected override def printGraphSnapshot(graph: G, console: OutputConsole): Unit = {
    console.writeln(
      "W",
      treeVertexes.sortedNames
    )

    console.writeln(
      "V\\W",
      (graph.vertexes -- treeVertexes).sortedNames
    )

    console.writeln(
      "E",
      treeEdges.toAnchorStrings(graph)
    )

    console.writeln()

    super.printGraphSnapshot(graph, console)
  }

  override protected def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
    val (nextTreeVertex, nextTreeEdge) =
      fringe
        .map(vertex => {
          val closestTreeVertex =
            closestTreeVertexByVertex(vertex)

          graph.getMinLinkBetween(vertex, closestTreeVertex)
            .map(vertex -> _)
        })
        .collect {
          case Some((vertex, bestEdge)) =>
            (vertex, bestEdge)
        }
        .minBy(_._2.weight)

    this.nextTreeVertex =
      nextTreeVertex

    treeVertexes +=
      nextTreeVertex

    treeEdges +=
      nextTreeEdge

    fringe =
      fringe.filter(_ != nextTreeVertex)

    fringe.foreach(vertex => {
      val minDistanceFromNextTreeVertex =
        graph.getMinWeightBetween(vertex, nextTreeVertex)

      if (minDistanceFromNextTreeVertex < minDistanceFromTreeByVertex(vertex)) {
        closestTreeVertexByVertex +=
          vertex -> nextTreeVertex

        minDistanceFromTreeByVertex +=
          vertex -> minDistanceFromNextTreeVertex
      }
    })

    if (fringe.isEmpty) {
      Conclude(graph)
    } else {
      GoOn(graph)
    }
  }

  override protected def printAfterMainStep(stepIndex: Int, graph: G, console: OutputConsole): Unit = {
    console.writeln("Vbar", nextTreeVertex.name)

    super.printAfterMainStep(stepIndex, graph, console)
  }

  override protected def printConclusion(stepIndex: Int, graph: G, console: OutputConsole): Unit = {
    console.writeln(
      "Branches of the spanning tree",
      treeEdges.toAnchorStrings(graph)
    )

    console.writeln()

    //TODO! Remove every ";" from the code!
    console.writeln(
      "Total weight of the spanning tree",
      treeWeight
    )
  }

  override def partialSolutionVertexes: Set[V] =
    treeVertexes

  override def partialSolutionLinks: Set[L] =
    treeEdges

  override def conclusionVertexes: Set[V] =
    treeVertexes

  override def conclusionLinks: Set[L] =
    treeEdges
}
