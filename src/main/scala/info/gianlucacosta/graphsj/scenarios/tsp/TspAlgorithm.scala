package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, ClassicWeightedLink, GoOn}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeEdge
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

class TspAlgorithm(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignEdge with ClassicWeightedLink

  override type V =
    TspRuntimeVertex

  override type L =
    ClassicRuntimeEdge with ClassicWeightedLink

  private var startVertex: V =
    _

  private var currentStrategy: Option[TspStrategy] =
    None




  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new TspRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeEdge(this) with ClassicWeightedLink

  override protected def onInit(): Outcome = {
    askForStartVertex() match {
      case Some(startVertex) =>
        this.startVertex =
          startVertex

        InputDialogs.askForItem(
          header =
            TspScenario.Name,
          message =
            "Please, choose a strategy:",
          items =
            TspStrategyFactoryRepository
              .strategyFactories
        ) match {
          case Some(strategyFactory) =>
            println(s"The user has chosen: ${strategyFactory}")

            InputDialogs.askYesNoCancel(
              header =
                TspScenario.Name,
              message =
                "Would you like to enforce triangularity in the graph?"
            ) match {
              case Some(shouldEnforceTriangularity) =>
                if (shouldEnforceTriangularity) {
                  val (updatedGraph, weightChanges) =
                    graph.enforceTriangularity()

                  if (weightChanges.nonEmpty) {
                    console.writeln("WEIGHT CHANGES TO ENFORCE TRIANGULARITY:")
                    console.writeln()
                    weightChanges.foreach(weightChange =>
                      console.writeln(s"* ${weightChange.link.toAnchorString(graph)}: ${weightChange}")
                    )
                  }

                  GoOn(updatedGraph)
                } else
                  GoOn()
              case None =>
                Cancel()
            }

            GoOn[V, L]()
          case None =>
            Cancel()
        }

      case None =>
        Cancel()
    }
  }

  override protected def onMainStep(): Outcome = {
    Cancel[V, L]()
  }

  override def hasInPartialSolution(vertex: V): Boolean =
    currentStrategy
      .exists(_.hasInPartialSolution(vertex))

  override def hasInPartialSolution(link: L): Boolean =
    currentStrategy
      .exists(_.hasInPartialSolution(link))

  override def hasInConclusion(vertex: TspRuntimeVertex): Boolean =
    currentStrategy
      .exists(_.hasInConclusion(vertex))

  override def hasInConclusion(link: L): Boolean =
    currentStrategy
      .exists(_.hasInConclusion(link))
}
