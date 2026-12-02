package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc
import info.gianlucacosta.graphsj.sdk.classic._

class SppAlgorithm(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignArc with ClassicWeightedLink

  override type V =
    SppRuntimeVertex

  override type L =
    ClassicRuntimeArc with ClassicWeightedLink

  private var pathVertexes: List[V] =
    Nil

  private var pathArcs: List[L] =
    Nil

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

  override protected def onInit(): ClassicAlgorithmStepOutcome[V, L] = {
    askForStartVertex() match {
      case Some(startVertex) =>
        pathVertexes =
          List(startVertex)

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

  override protected def printLegend(): Unit = {
    console.writeln("Vbar", "Vertex added to the shortest path in the current step")
  }

  override protected def onMainStep(): ClassicAlgorithmStepOutcome[V, L] = {
    val (nextPathVertex, nextPathLength) =
      fringe.map(vertex =>
        vertex -> _pathLengthByVertex(vertex)
      )
        .minBy(_._2)

    this.nextPathVertex =
      Some(nextPathVertex)

    pathVertexes :+=
      nextPathVertex

    pathArcs :+=
      graph.getMinLinkBetween(
        _closestPathVertexByVertex(nextPathVertex),
        nextPathVertex
      ).get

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

  override protected def printSnapshot(): Unit = {
    printPathData()

    super.printSnapshot()
  }

  override protected def printAfterMainStep(): Unit = {
    nextPathVertex.foreach(nextPathVertex => {
      console.writeln(
        "Vbar",
        nextPathVertex.name
      )
    })

    super.printAfterMainStep()
  }

  private def printPathData(): Unit = {
    console.writeln("Path vertexes", pathVertexes.map(_.name))
    console.writeln("Path edges", pathArcs.toAnchorStrings(graph))
    console.writeln("Path length", pathArcs.totalWeight)
  }

  override protected def printConclusion(): Unit = {
    printPathData()
  }

  override def hasInPartialSolution(vertex: SppRuntimeVertex): Boolean =
    pathVertexes.contains(vertex)

  override def hasInPartialSolution(link: ClassicRuntimeArc with ClassicWeightedLink): Boolean =
    pathArcs.contains(link)
}
