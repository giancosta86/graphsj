package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, Conclude, GoOn}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignLink, ClassicDesignVertex}
import info.gianlucacosta.helios.fx.dialogs.{Alerts, InputDialogs}

class HamiltonAlgorithm(verbose: Boolean)
  extends ClassicAlgorithm(verbose)
{
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignLink

  override type V =
    HamiltonRuntimeVertex

  override type L =
    HamiltonRuntimeArc

  private var startVertex: V =
    _

  private var predecessorsByVertex: Map[V,Set[V]] =
    Map()

  private var successorsByVertex: Map[V, Set[V]] =
    Map()

  private var reversedTourVertexes: List[V] =
    Nil

  private var reversedTourLinks: List[L] =
    Nil

  private def currentVertex: V =
    reversedTourVertexes.head

  private var fringeByVertex: Map[V, Set[V]] =
    Map()

  private def fringe: List[V] =
    (fringeByVertex(currentVertex) -- reversedTourVertexes)
      .toList
      .sortBy(_.name)

  private var shouldApplyOptimizationRules: Boolean =
    _

  private var discardedVertexes: Set[V] =
    Set()

  def isDiscarded(vertex: V): Boolean =
    discardedVertexes.contains(vertex)

  def isDiscarded(link: L): Boolean = {
    val (source, target) =
      graph.getAnchors(link)
        .get
        .toPair

    isDiscarded(target) &&
      reversedTourVertexes.nonEmpty &&
      source == currentVertex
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

  override protected def onInit(): Outcome =
    askForStartVertex() match {
      case Some(startVertex) =>
        this.startVertex =
          startVertex

        predecessorsByVertex =
          graph.predecessorsByVertex

        successorsByVertex =
          graph.successorsByVertex

        reversedTourVertexes =
          List(startVertex)

        fringeByVertex =
          Map(startVertex -> successorsByVertex(startVertex))

        InputDialogs.askYesNoCancel(
            message =
              "Enable optimization rules?",
            header =
              HamiltonScenario.Name
          ) match {
          case Some(shouldApplyOptimizationRules) =>
            this.shouldApplyOptimizationRules =
              shouldApplyOptimizationRules

            tryToApplyOptimizationRules()

            GoOn()

          case None =>
            Cancel()
        }

      case None =>
        Cancel()
    }

  private def tryToApplyOptimizationRules(): Unit = {
    if (!shouldApplyOptimizationRules) {
      return
    }

    val fringeVertexesWithOnePredecessor: List[V] =
      fringe.filter(
        predecessorsByVertex(_).size == 1
      )

    fringeVertexesWithOnePredecessor match {
      case singleVertex :: Nil =>
        fringeByVertex +=
          currentVertex -> Set(singleVertex)

      case _ :: _ :: _ =>
        fringeByVertex +=
          currentVertex -> Set()

      case _ =>
        // Just do nothing
    }

    fringeByVertex +=
      currentVertex ->
        fringe
          .toSet
          .filter(fringeVertex => {
            val isSingleSuccessor =
              predecessorsByVertex(fringeVertex)
                .exists(
                  predecessor =>
                    successorsByVertex(predecessor).size == 1
                )

            !isSingleSuccessor
          })

      discardedVertexes =
        if (reversedTourVertexes.nonEmpty) {
          successorsByVertex(currentVertex)
            .filter(successor =>
              !fringeByVertex(currentVertex).contains(successor) &&
                !reversedTourVertexes.contains(successor)
            )
        } else
          Set()
  }

  override protected def printSnapshot(): Unit = {
    if (discardedVertexes.nonEmpty) {
      console.writeln(
        "Discarded vertexes",
        discardedVertexes.sortedNames
      )
    }
  }

  override protected def onMainStep(): Outcome = {
    fringe match {
      case nextVertex :: _ =>
        fringeByVertex +=
          currentVertex ->
            (fringeByVertex(currentVertex) - nextVertex)

        val linkToAdd =
          graph
            .getLinksBetween(currentVertex, nextVertex)
            .head

        reversedTourVertexes =
          nextVertex :: reversedTourVertexes

        reversedTourLinks =
          linkToAdd :: reversedTourLinks

        fringeByVertex +=
          nextVertex -> successorsByVertex(nextVertex)

        tryToApplyOptimizationRules()

        GoOn()

      case Nil =>
        val closingArc: Option[L] =
          if (reversedTourVertexes.size == graph.vertexes.size)
            graph
              .getLinksBetween(currentVertex, startVertex)
              .headOption
          else
            None

        closingArc match {
          case Some(closingArc) =>
            reversedTourVertexes =
              startVertex :: reversedTourVertexes

            reversedTourLinks =
              closingArc :: reversedTourLinks

            Conclude()

          case None =>
            reversedTourLinks =
              if (reversedTourLinks.nonEmpty)
                reversedTourLinks.tail
              else
                reversedTourLinks

            reversedTourVertexes =
              reversedTourVertexes.tail

            if (reversedTourVertexes.nonEmpty) {
              console.writeln()
              console.writeln(s"Backtracking to vertex '${currentVertex.name}'...")

              GoOn()
            } else {
              console.writeln()
              console.writeln("*** NO SOLUTION CAN BE FOUND ***")

              Cancel()
            }
        }
    }
  }

  override protected def printAfterMainStep(): Unit = {
    if (!conclusionReached) {
      console.writeln(
        "Vertexes in the partial cycle",
        reversedTourVertexes
          .reverse
          .map(_.name)
      )
    }
  }

  override protected def printConclusion(): Unit = {
    console.writeln(
      "Vertexes in the Hamiltonian cycle",
      reversedTourVertexes
        .reverse
        .map(_.name)
    )
  }

  override def hasInPartialSolution(vertex: HamiltonRuntimeVertex): Boolean =
    reversedTourVertexes.contains(vertex)

  override def hasInPartialSolution(link: HamiltonRuntimeArc): Boolean =
    reversedTourLinks.contains(link)

  override def hasInConclusion(vertex: HamiltonRuntimeVertex): Boolean =
    true

  override def hasInConclusion(link: HamiltonRuntimeArc): Boolean =
    reversedTourLinks.contains(link)
}
