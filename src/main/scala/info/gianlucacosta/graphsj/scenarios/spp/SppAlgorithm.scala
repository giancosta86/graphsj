package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.eighthbridge.facets.Weight
import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithmStepOutcome.OptionExtensions
import info.gianlucacosta.graphsj.sdk.classic._
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc

class SppAlgorithm(verbose: Boolean) extends ClassicDirectedAlgorithm(verbose) {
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

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new SppRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeArc(this) with ClassicWeightedLink

  override protected def handleInit(): Outcome =
    askForStartVertex()
      .mapToOutcome(startVertex => {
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

        GoOn()
      })

  override protected def handleMainStep(): Outcome = {
    val (nextPathVertex, nextPathLength) =
      fringe.map(vertex =>
        vertex -> _pathLengthByVertex(vertex)
      )
        .minBy(_._2)

    console.writeln()
    console.writeln(
      "Next path vertex",
      nextPathVertex.name
    )
    console.writeln()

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
      Succeed()
    else {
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
    console.writeln()
    console.writeln("Path vertexes", pathVertexes.map(_.name))
    console.writeln()
    console.writeln("Path edges", pathArcs.toAnchorStrings(graph))
  }

  override protected def onSuccess(): Unit = {
    super.onSuccess()

    printSnapshot()
  }

  override def hasInPartialSolution(vertex: V): Boolean =
    pathVertexes.contains(vertex)

  override def hasInPartialSolution(link: L): Boolean =
    pathArcs.contains(link)
}
