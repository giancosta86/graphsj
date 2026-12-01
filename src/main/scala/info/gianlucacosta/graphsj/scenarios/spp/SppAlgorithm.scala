package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.scenarios.classic.{Cancel, ClassicAlgorithm, ClassicAlgorithmStepOutcome, ClassicWeightedLink, Conclude, GoOn}
import info.gianlucacosta.graphsj.scenarios.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.scenarios.classic.runtime.ClassicRuntimeArc
import info.gianlucacosta.graphsj.sdk.OutputConsole

class SppAlgorithm(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignArc with ClassicWeightedLink

  override type V =
    SppRuntimeVertex

  override type L =
    ClassicRuntimeArc with ClassicWeightedLink

  private var pathVertexes: Set[V] =
    Set()

  private var pathArcs: Set[L] =
    Set()

  private var _closestPathVertexByVertex: Map[V, V] =
    Map()

  def closestPathVertexByVertex: Map[V, V] =
    _closestPathVertexByVertex

  private var _pathLengthByVertex: Map[V, Weight] =
    Map()

  def pathLengthByVertex: Map[V, Weight] =
    _pathLengthByVertex

  private var fringe: List[V] =
    Nil

  private var nextPathVertex: Option[V] =
    None

  override protected def createRuntimeVertex(designVertex: DesignV): SppRuntimeVertex =
    new SppRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeArc(this) with ClassicWeightedLink

  override protected def onInit(graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
    askForStartVertex(graph) match {
      case Some(startVertex) =>
        pathVertexes =
          Set(startVertex)

        fringe =
          (graph.vertexes - startVertex)
            .toList
            .sortBy(_.name)

        _closestPathVertexByVertex =
          fringe
            .map(_ -> startVertex)
            .toMap

        _pathLengthByVertex =
          Map[V, Weight](startVertex -> 0) ++
            fringe.map(vertex =>
              vertex -> graph.getMinWeightBetween(startVertex, vertex)
            )
              .toMap

        GoOn(graph)
      case None =>
        Cancel(graph)
    }
  }

  override protected def printLegend(graph: G, console: OutputConsole): Unit = {
    console.writeln("Vbar", "Vertex added to the shortest path in the current step")
  }

  protected override def printGraphSnapshot(graph: G, console: OutputConsole): Unit = {
    nextPathVertex.foreach(nextPathVertex => {
      console.writeln(
        "Vbar",
        nextPathVertex.name
      )
    })

    printPathData(graph, console)

    super.printGraphSnapshot(graph, console)
  }

  private def printPathData(graph: G, console: OutputConsole): Unit = {
    console.writeln("Path vertexes", pathVertexes.map(_.name))
    console.writeln("Path edges", pathArcs.toAnchorStrings(graph))
    console.writeln("Path length", pathArcs.totalWeight)
  }

  override protected def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
    val (nextPathVertex, nextPathLength) =
      fringe.map(vertex =>
        vertex -> _pathLengthByVertex(vertex)
      )
        .minBy(_._2)

    this.nextPathVertex =
      Some(nextPathVertex)

    pathArcs +=
      graph.getMinLinkBetween(
        pathVertexes.last,
        nextPathVertex
      ).get

    pathVertexes +=
      nextPathVertex

    fringe =
      fringe.remove(nextPathVertex)

    fringe.foreach(vertex => {
      val potentialPathLengthForVertex =
        nextPathLength + graph.getMinWeightBetween(nextPathVertex, vertex)

      if (potentialPathLengthForVertex < _pathLengthByVertex(vertex)) {
        _closestPathVertexByVertex +=
          vertex -> nextPathVertex

        _pathLengthByVertex +=
          vertex -> potentialPathLengthForVertex
      }
    })

    if (fringe.isEmpty)
      Conclude(graph)
    else
      GoOn(graph)
  }

  override protected def printAfterMainStep(stepIndex: Int, graph: G, console: OutputConsole): Unit = {
    printPathData(graph, console)
  }

  override protected def printConclusion(stepIndex: Int, graph: G, console: OutputConsole): Unit = {
    printPathData(graph, console)
  }

  override def partialSolutionVertexes: Set[V] =
    pathVertexes

  override def partialSolutionLinks: Set[L] =
    pathArcs

  override def conclusionVertexes: Set[V] =
    pathVertexes

  override def conclusionLinks: Set[L] =
    pathArcs
}
