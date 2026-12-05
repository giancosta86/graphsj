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

      case one :: another :: _ =>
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

        reversedTourLinks =
          linkToAdd :: reversedTourLinks

        reversedTourVertexes =
          nextVertex :: reversedTourVertexes

        fringeByVertex +=
          nextVertex -> successorsByVertex(nextVertex)

        tryToApplyOptimizationRules()

        GoOn()

      case Nil =>
        if (
          reversedTourVertexes.size == graph.vertexes.size
          &&
            graph.getLinksBetween(currentVertex, startVertex).nonEmpty
        ) {
          Conclude()
        } else {
          reversedTourVertexes =
            reversedTourVertexes.tail

          reversedTourLinks =
            reversedTourLinks.tail

          if (reversedTourVertexes.nonEmpty) {
            console.writeln()
            console.writeln("Backtracking...")

            GoOn()
          } else {
            console.writeln()
            console.writeln("*** NO SOLUTION CAN BE FOUND ***")

            Cancel()
          }
        }
    }
  }

  override def hasInPartialSolution(vertex: HamiltonRuntimeVertex): Boolean =
    reversedTourVertexes.contains(vertex)

  override def hasInPartialSolution(link: HamiltonRuntimeArc): Boolean =
    reversedTourLinks.contains(link)

  override def hasInConclusion(vertex: HamiltonRuntimeVertex): Boolean =
    true
}
