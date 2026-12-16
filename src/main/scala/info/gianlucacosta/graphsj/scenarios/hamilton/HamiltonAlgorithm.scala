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

  private var reversedCircuitVertexes: List[V] =
    Nil

  private var reversedCircuitArcs: List[L] =
    Nil

  private def currentVertex: Option[V] =
    reversedCircuitVertexes
      .headOption

  private var fringeByVertex: Map[V, Set[V]] =
    Map()

  private val fringeVertexesToRestore: mutable.Stack[Map[V, Set[V]]] =
    mutable.Stack[Map[V, Set[V]]]()

  def isDiscarded(vertex: V): Boolean = {
    if (reversedCircuitVertexes.contains(vertex) || fringeByVertex.isEmpty)
      false
    else
      currentVertex.exists(currentVertex =>
        !fringeByVertex(currentVertex)
          .contains(vertex)
      )
  }

  def isDiscarded(arc: L): Boolean = {
    if (reversedCircuitArcs.contains(arc) || fringeByVertex.isEmpty)
      false
    else {
      val (source, target) =
        graph.getAnchors(arc)
          .get
          .toPair

      !fringeByVertex(source)
        .contains(target)
    }
  }

  private var shouldApplyPruningRules: Boolean =
    false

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

        reversedCircuitVertexes =
          List(startVertex)

        fringeByVertex =
          successorsByVertex
            .map {
              case (vertex, successors) =>
                vertex ->
                  (successors - startVertex)
            }

        InputDialogs.askYesNoCancel(
          header =
            HamiltonScenario.Name,
          message =
            "Enable pruning rules?"
        )
          .mapToOutcome(shouldApplyPruningRules => {
            this.shouldApplyPruningRules =
              shouldApplyPruningRules

            printCurrentVertex()

            if (shouldApplyPruningRules) {
              applyCurrentFringePruningRules()
            } else {
              console.writeln()
              printFringeByVertex()
            }

            GoOn()
          })
      })

  private def applyCurrentFringePruningRules(): Unit = {
    currentVertex.foreach(currentVertex => {
      console.writeEmphasized("Applying current-fringe pruning rules")

      var currentFringe: Set[V] =
        fringeByVertex(currentVertex)

      console.writeln("Current fringe before pruning", currentFringe.sortedNames)

      console.writeln()

      val fringeVertexesWithCurrentVertexAsUniquePredecessor =
        currentFringe
          .filter(
            predecessorsByVertex(_).size == 1
          )

      fringeVertexesWithCurrentVertexAsUniquePredecessor.size match {
        case 0 =>
          //Just do nothing

        case 1 =>
          val singleVertex =
            fringeVertexesWithCurrentVertexAsUniquePredecessor.head

          currentFringe =
            Set(singleVertex)

        case _ =>
          currentFringe =
            Set()
      }

      currentFringe =
        currentFringe
          .filter(fringeVertex => {
            val isSingleSuccessorOfNonCircuitVertex =
              (predecessorsByVertex(fringeVertex) -- reversedCircuitVertexes)
                .exists(
                  predecessor =>
                    successorsByVertex(predecessor).size == 1
                )

            !isSingleSuccessorOfNonCircuitVertex
          })

      fringeByVertex +=
        currentVertex -> currentFringe

      console.writeln("Current fringe after pruning", currentFringe.sortedNames)
      console.writeln()
    })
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
            fringeByVertex +=
              currentVertex ->
                (fringeByVertex(currentVertex) - nextVertex)

            val linkToAdd =
              graph
                .getLinksBetween(currentVertex, nextVertex)
                .head

            reversedCircuitVertexes =
              nextVertex :: reversedCircuitVertexes

            reversedCircuitArcs =
              linkToAdd :: reversedCircuitArcs

            fringeByVertex +=
              nextVertex ->
                (successorsByVertex(nextVertex) -- reversedCircuitVertexes)

            if (shouldApplyPruningRules) {
              applyCurrentFringePruningRules()

              applyForwardStepPruningRules(
                currentVertex =
                  currentVertex,
                nextVertex =
                  nextVertex
              )
            }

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

  private def printCurrentVertex(): Unit = {
    var currentVertexName =
      currentVertex
        .map(_.name)
        .getOrElse("ø")

    console.writeln("Current vertex", currentVertexName)
  }

  private def applyForwardStepPruningRules(currentVertex: V, nextVertex: V): Unit = {
    console.writeEmphasized("Applying forward-step pruning rules")

    console.writeSubHeader("Before pruning")

    printFringeByVertex()

    val fringeVertexesToRemoveByVertex: Map[V, Set[V]] =
      fringeByVertex.map {
        case (vertex, vertexFringe) =>
          vertex ->
            (
              if (vertex == currentVertex)
                vertexFringe - nextVertex
              else
                Set(currentVertex)
            )
      }

    fringeVertexesToRestore.push(fringeVertexesToRemoveByVertex)

    fringeByVertex =
      fringeByVertex.map {
        case (vertex, vertexFringe) =>
          vertex ->
            (vertexFringe -- fringeVertexesToRemoveByVertex(vertex))
      }

    console.writeln()
    console.writeSubHeader("After pruning")

    printFringeByVertex()

    console.writeln()
  }

  private def backtrack(): Unit = {
    console.writeEmphasized("Backtracking")

    reversedCircuitVertexes =
      reversedCircuitVertexes.tail

    reversedCircuitArcs =
      if (reversedCircuitArcs.nonEmpty)
        reversedCircuitArcs.tail
      else
        Nil

    if (shouldApplyPruningRules) {
      val fringeVertexesToRestoreByVertex =
        fringeVertexesToRestore.pop()

      fringeByVertex =
        fringeByVertex.map {
          case (vertex, vertexFringe) =>
            vertex ->
              (vertexFringe ++ fringeVertexesToRestoreByVertex(vertex))
        }
    }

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
