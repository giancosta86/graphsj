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

  private var stackOfFringeByVertexBeforeLocalPruning: List[Map[V, Set[V]]] =
    Nil

  private def currentVertex: Option[V] =
    reversedCircuitVertexes.headOption

  private var fringeByVertex: Map[V, Set[V]] =
    Map()

  def isDiscarded(vertex: V): Boolean =
    currentVertex.exists(currentVertex => {
      val successorsForCurrentVertex =
        successorsByVertex
          .getOrElse(
            currentVertex,
            Set()
          )

      val fringeForCurrentVertex =
        fringeByVertex
          .getOrElse(
            currentVertex,
            Set()
          )

      (successorsForCurrentVertex -- fringeForCurrentVertex)
        .contains(vertex)
    })

  def isDiscarded(arc: L): Boolean = {
    val (source, target) =
      graph.getAnchors(arc)
        .get
        .toPair

    fringeByVertex.get(source) match {
      case Some(sourceFringe) =>
        !sourceFringe.contains(target)

      case None =>
        false
    }
  }

  private def fringe: List[V] =
    currentVertex.map(currentVertex =>
      (fringeByVertex(currentVertex) -- reversedCircuitVertexes)
          .toList
          .sortBy(_.name)
      )
      .getOrElse(Nil)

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
          Map(startVertex -> successorsByVertex(startVertex))

        InputDialogs.askYesNoCancel(
          message =
            "Enable pruning rules?",
          header =
            HamiltonScenario.Name
        ) match {
          case Some(shouldApplyPruningRules) =>
            this.shouldApplyPruningRules =
              shouldApplyPruningRules

            if (shouldApplyPruningRules) {
              applyGlobalPruningRules()
            }

            GoOn()

          case None =>
            Cancel()
        }

      case None =>
        Cancel()
    }

  private def applyGlobalPruningRules(): Unit = {
    currentVertex.foreach(currentVertex => {
      var fringeForCurrentVertex: Set[V] =
        fringeByVertex.getOrElse(
          currentVertex,
          Set()
        )

      val vertexesWithOnePredecessor =
        fringeForCurrentVertex.filter(
          predecessorsByVertex(_).size == 1
        )

      vertexesWithOnePredecessor.size match {
        case 0 =>
          //Just do nothing

        case 1 =>
          val singleVertex =
            vertexesWithOnePredecessor.head

          fringeForCurrentVertex =
            Set(singleVertex)

        case _ =>
          fringeForCurrentVertex =
            Set()
      }

      fringeForCurrentVertex =
        fringeForCurrentVertex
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
        currentVertex -> fringeForCurrentVertex
    })
  }

  private def applyForwardPruningRules(currentVertex: V, nextVertex: V): Unit = {
    stackOfFringeByVertexBeforeLocalPruning =
      fringeByVertex::stackOfFringeByVertexBeforeLocalPruning

    fringeByVertex =
      fringeByVertex.map {
        case (vertex, vertexFringe) =>
          vertex ->
            (
              if (vertex == currentVertex)
                Set(nextVertex)
              else
                vertexFringe - nextVertex
            )
      }
  }

  override protected def printSnapshot(): Unit = {
    console.writeln(
      "Current vertex",
      currentVertex
        .map(_.name)
        .getOrElse("ø")
    )

    console.writeln()

    console.writeln("FRINGE BY VERTEX:")

    fringeByVertex
      .keySet
      .toList
      .sortBy(_.name)
      .foreach(keyVertex =>
        console.writeln(
          keyVertex.name,
          fringeByVertex(keyVertex).sortedNames
        )
      )
  }

  override protected def onMainStep(): Outcome = {
    fringe match {
      case nextVertex :: _ =>
        fringeByVertex +=
          currentVertex.get ->
            (fringeByVertex(currentVertex.get) - nextVertex)

        val linkToAdd =
          graph
            .getLinksBetween(currentVertex.get, nextVertex)
            .head

        reversedCircuitVertexes =
          nextVertex :: reversedCircuitVertexes

        reversedCircuitLinks =
          linkToAdd :: reversedCircuitLinks

        fringeByVertex +=
          nextVertex -> successorsByVertex(nextVertex)

        if (shouldApplyPruningRules) {
          applyGlobalPruningRules()

          applyForwardPruningRules(
            currentVertex =
              currentVertex.get,
            nextVertex =
              nextVertex
          )
        }

        GoOn()

      case Nil =>
        val closingArc: Option[L] =
          currentVertex.flatMap(currentVertex =>
            if (reversedCircuitVertexes.size == graph.vertexes.size)
              graph
                .getLinksBetween(currentVertex, startVertex)
                .headOption
            else
              None
          )

        closingArc match {
          case Some(closingArc) =>
            reversedCircuitVertexes =
              startVertex :: reversedCircuitVertexes

            reversedCircuitLinks =
              closingArc :: reversedCircuitLinks

            Conclude()

          case None =>
            backtrack()
        }
    }
  }

  private def backtrack(): Outcome = {
    reversedCircuitLinks =
      if (reversedCircuitLinks.nonEmpty)
        reversedCircuitLinks.tail
      else
        Nil

    currentVertex match {
      case Some(currentVertex) =>
        reversedCircuitVertexes =
          reversedCircuitVertexes.tail

        fringeByVertex =
          stackOfFringeByVertexBeforeLocalPruning.head

        stackOfFringeByVertexBeforeLocalPruning =
          stackOfFringeByVertexBeforeLocalPruning.tail

        console.writeln()
        console.writeln(s"Backtracking to vertex '${currentVertex.name}'...")

        GoOn()

      case None =>
        console.writeln()
        console.writeln("*** NO SOLUTION CAN BE FOUND ***")

        Cancel()
    }
  }

  override protected def printAfterMainStep(): Unit = {
    if (!conclusionReached) {
      console.writeln(
        "Vertexes in the partial circuit",
        reversedCircuitVertexes
          .reverse
          .map(_.name)
      )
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
