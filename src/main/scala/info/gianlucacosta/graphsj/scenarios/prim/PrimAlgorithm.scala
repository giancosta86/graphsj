package info.gianlucacosta.graphsj.scenarios.prim

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeEdge
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, ClassicAlgorithmStepOutcome, ClassicWeightedLink, Conclude, GoOn}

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

  protected override def printGraphSnapshot(stepIndex: Int, graph: G, console: OutputConsole): Unit = {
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

    super.printGraphSnapshot(stepIndex, graph, console)
  }

  override protected def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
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

    this.nextTreeVertex =
      nextTreeVertex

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

  override def hasInPartialSolution(vertex: V): Boolean =
    treeVertexes.contains(vertex)

  override def hasInPartialSolution(link: L): Boolean =
    treeEdges.contains(link)

  override def hasInConclusion(link: ClassicRuntimeEdge with ClassicWeightedLink): Boolean = super.hasInConclusion(link)
}
