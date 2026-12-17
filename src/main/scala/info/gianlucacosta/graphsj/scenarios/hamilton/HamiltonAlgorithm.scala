package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithmStepOutcome.OptionExtensions
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.{ClassicAlgorithm, ClassicDirectedAlgorithm, Fail, GoOn, Succeed}
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

import scala.collection.mutable

class HamiltonAlgorithm(verbose: Boolean)
  extends ClassicDirectedAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignArc

  override type V =
    HamiltonRuntimeVertex

  override type L =
    HamiltonRuntimeArc

  private var startVertex: V =
    _

  private var predecessorsByVertex: Map[V, Set[V]] =
    Map()

  private var successorsByVertex: Map[V, Set[V]] =
    Map()

  private var exploredVertexesByVertex: Map[V, Set[V]] =
    Map()

  private var reversedCircuitVertexes: List[V] =
    Nil

  private var reversedCircuitArcs: List[L] =
    Nil

  private def currentVertex: Option[V] =
    reversedCircuitVertexes
      .headOption

  private var shouldApplyPruningRules: Boolean =
    false

  private var fringeByVertex: Map[V, Set[V]] =
    Map()

  def isActive(vertex: V): Boolean = {
    if (reversedCircuitVertexes.contains(vertex) || fringeByVertex.isEmpty)
      true
    else
      currentVertex.exists(currentVertex =>
        fringeByVertex(currentVertex)
          .contains(vertex)
      )
  }

  def isActive(arc: L): Boolean = {
    if (reversedCircuitArcs.contains(arc) || fringeByVertex.isEmpty)
      true
    else
      currentVertex.exists(currentVertex => {
        val (source, target) =
          graph.getAnchors(arc)
            .get
            .toPair

        source == currentVertex &&
          (
            fringeByVertex(currentVertex).contains(target) ||
              (
                target == startVertex &&
                  reversedCircuitVertexes.size == graph.vertexes.size
              )
          )
      })
  }

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new HamiltonRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new HamiltonRuntimeArc(this)

  override protected def checkRequirements(): Unit = {
    super.checkRequirements()

    require(
      graph.rootVertexes.isEmpty,
      "No solution can exist when there are root vertexes!"
    )

    require(
      graph.leafVertexes.isEmpty,
      "No solution can exist when there are leaf vertexes!"
    )
  }

  override protected def handleInit(): Outcome =
    askForStartVertex()
      .mapToOutcome(startVertex => {
        this.startVertex =
          startVertex

        predecessorsByVertex =
          graph.predecessorsByVertex

        successorsByVertex =
          graph.successorsByVertex

        exploredVertexesByVertex =
          graph
            .vertexes
            .map(_ -> Set[V]())
            .toMap

        reversedCircuitVertexes =
          List(startVertex)

        InputDialogs.askYesNoCancel(
          header =
            HamiltonScenario.Name,
          message =
            "Enable pruning rules?"
        )
          .mapToOutcome(shouldApplyPruningRules => {
            this.shouldApplyPruningRules =
              shouldApplyPruningRules

            updateFringeByVertex()

            printCurrentVertex()

            console.writeln()

            printFringeByVertex()

            GoOn()
          })
      })

  private def updateFringeByVertex(): Unit = {
    fringeByVertex =
      successorsByVertex.map {
        case (vertex, successors) =>
          val exploredVertexes =
            exploredVertexesByVertex(vertex)

          val baseFringe: Set[V] =
            successors --
              reversedCircuitVertexes --
              exploredVertexes

          val actualFringe =
            if (shouldApplyPruningRules)
              pruneFringe(vertex, baseFringe)
            else {
              baseFringe
            }

          vertex -> actualFringe
      }
  }

  private def pruneFringe(vertex: V, fringe: Set[V]): Set[V] = {
    var result =
      fringe

    val fringeVertexesWithUniquePredecessor =
      result
        .filter(
          predecessorsByVertex(_).size == 1
        )

    fringeVertexesWithUniquePredecessor.size match {
      case 0 =>
        //Just do nothing

      case 1 =>
        val singleVertex =
          fringeVertexesWithUniquePredecessor.head

        result =
          Set(singleVertex)

      case _ =>
        result =
          Set()
    }

    result =
      result
        .filter(fringeVertex => {
          val freePredecessors =
            predecessorsByVertex(fringeVertex) - vertex -- reversedCircuitVertexes

          !freePredecessors
              .exists(
                freePredecessor =>
                  (successorsByVertex(freePredecessor) - vertex).size <= 1
              )
        })

    result
  }

  private def printCircuitVertexes(): Unit = {
    val description =
      if (reversedCircuitVertexes.size == graph.vertexes.size + 1)
        "Hamiltonian circuit"
      else
        "Current path"

    console.writeln(
      description,
      reversedCircuitVertexes
        .reverse
        .map(_.name)
    )
  }

  private def printFringeByVertex(): Unit = {
    console.writeln("FRINGE BY VERTEX:")
    console.writeln()

    fringeByVertex
      .keySet
      .toList
      .sortBy(_.name)
      .foreach(keyVertex =>
        console.writeln(
          "* " + keyVertex.name,
          fringeByVertex(keyVertex).sortedNames
        )
      )
  }

  override protected def handleMainStep(): Outcome = {
    currentVertex match {
      case Some(currentVertex) =>
        val currentFringe =
          fringeByVertex(currentVertex)
            .toList
            .sortBy(_.name)

        currentFringe match {
          case nextVertex :: _ =>
            val linkToAdd =
              graph
                .getLinksBetween(currentVertex, nextVertex)
                .head

            reversedCircuitVertexes =
              nextVertex :: reversedCircuitVertexes

            reversedCircuitArcs =
              linkToAdd :: reversedCircuitArcs

            exploredVertexesByVertex +=
              currentVertex ->
                (exploredVertexesByVertex(currentVertex) + nextVertex)

            exploredVertexesByVertex +=
              nextVertex -> Set()

            updateFringeByVertex()

            printStepEnd()
            printCurrentVertex()
            console.writeln()
            printFringeByVertex()
            console.writeln()
            printCircuitVertexes()

            GoOn()

          case Nil =>
            val closingArc: Option[L] =
              if (reversedCircuitVertexes.size == graph.vertexes.size)
                graph
                  .getLinksBetween(currentVertex, startVertex)
                  .headOption
              else
                None

            closingArc match {
              case Some(closingArc) =>
                reversedCircuitVertexes =
                  startVertex :: reversedCircuitVertexes

                reversedCircuitArcs =
                  closingArc :: reversedCircuitArcs

                Succeed()

              case None =>
                backtrack()

                GoOn()
            }
        }

      case None =>
        Fail()
    }
  }

  private def printCurrentVertex(): Unit =
    currentVertex
      .map(name =>
        console.writeln("Current vertex", name)
      )
      .getOrElse(
        console.writeln("(no current vertex)")
      )

  private def backtrack(): Unit = {
    console.writeEmphasized("Backtracking")

    reversedCircuitVertexes =
      reversedCircuitVertexes.tail

    reversedCircuitArcs =
      if (reversedCircuitArcs.nonEmpty)
        reversedCircuitArcs.tail
      else
        Nil

    updateFringeByVertex()

    printCurrentVertex()

    console.writeln()

    printFringeByVertex()
  }

  override protected def onSuccess(): Unit = {
    super.onSuccess()

    printCircuitVertexes()
  }

  override def hasInPartialSolution(vertex: HamiltonRuntimeVertex): Boolean =
    reversedCircuitVertexes.contains(vertex)

  override def hasInPartialSolution(link: HamiltonRuntimeArc): Boolean =
    reversedCircuitArcs.contains(link)
}
