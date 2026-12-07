package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, Conclude, GoOn}
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

class HamiltonAlgorithm(verbose: Boolean)
  extends ClassicAlgorithm(verbose) {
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

  private var reversedCircuitLinks: List[L] =
    Nil

  private def currentVertex: Option[V] =
    reversedCircuitVertexes.headOption

  private var fringeByVertex: Map[V, Set[V]] =
    Map()

  private var fringeVertexesToRestoreStack: List[Map[V, Set[V]]] =
    Nil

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
    if (reversedCircuitLinks.contains(arc) || fringeByVertex.isEmpty)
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

  override protected def onInit(): Outcome =
    askForStartVertex() match {
      case Some(startVertex) =>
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
            .mapValues(_ - startVertex)

        InputDialogs.askYesNoCancel(
          header =
            HamiltonScenario.Name,
          message =
            "Enable pruning rules?"
        ) match {
          case Some(shouldApplyPruningRules) =>
            this.shouldApplyPruningRules =
              shouldApplyPruningRules

            if (shouldApplyPruningRules) {
              applyCurrentFringePruningRules()
            }

            GoOn()

          case None =>
            Cancel()
        }

      case None =>
        Cancel()
    }

  private def applyCurrentFringePruningRules(): Unit = {
    currentVertex.foreach(currentVertex => {
      var currentFringe: Set[V] =
        fringeByVertex(currentVertex)

      val fringeVertexesWithOnePredecessor =
        currentFringe
          .filter(
            predecessorsByVertex(_).size == 1
          )

      fringeVertexesWithOnePredecessor.size match {
        case 0 =>
          //Just do nothing

        case 1 =>
          val singleVertex =
            fringeVertexesWithOnePredecessor.head

          currentFringe =
            Set(singleVertex)

        case _ =>
          currentFringe =
            Set()
      }

      currentFringe =
        currentFringe
          .filter(fringeVertex => {
            val isSingleSuccessorOfNonCurrentVertex =
              (predecessorsByVertex(fringeVertex) - currentVertex)
                .exists(
                  predecessor =>
                    successorsByVertex(predecessor).size == 1
                )

            !isSingleSuccessorOfNonCurrentVertex
          })

      fringeByVertex +=
        currentVertex -> currentFringe
    })
  }

  override protected def printSnapshot(): Unit = {
    console.writeln(
      "Circuit vertexes",
      reversedCircuitVertexes
        .reverse
        .map(_.name)
    )

    console.writeln()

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

  override protected def onMainStep(): Outcome = {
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

            reversedCircuitLinks =
              linkToAdd :: reversedCircuitLinks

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

                reversedCircuitLinks =
                  closingArc :: reversedCircuitLinks

                Conclude()

              case None =>
                backtrack()

                GoOn()
            }
        }

      case None =>
        console.writeln()
        console.writeln("*** NO SOLUTION CAN BE FOUND ***")
        console.writeln()

        Cancel()
    }
  }

  private def applyForwardStepPruningRules(currentVertex: V, nextVertex: V): Unit = {
    val fringeVertexesToRemove: Map[V, Set[V]] =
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

    fringeVertexesToRestoreStack =
      fringeVertexesToRemove :: fringeVertexesToRestoreStack

    fringeByVertex =
      fringeByVertex.map {
        case (vertex, vertexFringe) =>
          vertex ->
            (vertexFringe -- fringeVertexesToRemove(vertex))
      }
  }

  private def backtrack(): Unit = {
    console.writeln()

    console.writeln("Backtracking...")
    console.writeln()

    reversedCircuitLinks =
      if (reversedCircuitLinks.nonEmpty)
        reversedCircuitLinks.tail
      else
        Nil

    reversedCircuitVertexes =
      reversedCircuitVertexes.tail

    if (shouldApplyPruningRules) {
      val fringeVertexesToRestoreByVertex =
        fringeVertexesToRestoreStack.head

      fringeVertexesToRestoreStack =
        fringeVertexesToRestoreStack.tail

      fringeByVertex =
        fringeByVertex.map {
          case (vertex, vertexFringe) =>
            vertex ->
              (vertexFringe ++ fringeVertexesToRestoreByVertex(vertex))
        }
    }
  }

  override protected def printConclusion(): Unit = {
    console.writeln(
      "Vertexes in the Hamiltonian circuit",
      reversedCircuitVertexes
        .reverse
        .map(_.name)
    )
  }

  override def hasInPartialSolution(vertex: HamiltonRuntimeVertex): Boolean =
    reversedCircuitVertexes.contains(vertex)

  override def hasInPartialSolution(link: HamiltonRuntimeArc): Boolean =
    reversedCircuitLinks.contains(link)

  override def hasInConclusion(vertex: HamiltonRuntimeVertex): Boolean =
    true

  override def hasInConclusion(link: HamiltonRuntimeArc): Boolean =
    reversedCircuitLinks.contains(link)
}
