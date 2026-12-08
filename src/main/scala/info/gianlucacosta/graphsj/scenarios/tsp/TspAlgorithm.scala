package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithmStepOutcome.OptionExtensions
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, ClassicWeightedLink, Conclude, GoOn}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

class TspAlgorithm(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignEdge with ClassicWeightedLink

  override type V =
    TspRuntimeVertex

  override type L =
    TspRuntimeEdge

  private var strategy: Option[TspStrategy] =
    None

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new TspRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new TspRuntimeEdge(this)

  override protected def onInit(): Outcome = {
    InputDialogs.askForItem(
        header =
          TspScenario.Name,
        message =
          "Please, choose a strategy:",
        items =
          TspStrategyFactoryRepository
            .strategyFactories
      )
      .mapToOutcome(strategyFactory => {
        InputDialogs.askYesNoCancel(
          header =
            TspScenario.Name,
          message =
            "Would you like to enforce triangularity in the graph?"
        ).mapToOutcome(shouldEnforceTriangularity => {
          val actualGraph =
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

              updatedGraph
            } else
              graph

          askForStartVertex().mapToOutcome(startVertex => {
            val strategy =
              strategyFactory.createStrategy()

            val strategyInitOutcome = {
              this.strategy =
                Some(strategy)

              strategy
                .onInit(
                  graph=
                    actualGraph,
                  console =
                    console,
                  startVertex=
                    startVertex
                  )
            }

            if (strategyInitOutcome.graph.nonEmpty)
              strategyInitOutcome
            else
              strategyInitOutcome
                .withGraph(actualGraph)
          })
        })
      })
  }

  override protected def onMainStep(): Outcome = {
    strategy.mapToOutcome(strategy => {
      val strategyOutcome =
        strategy.onMainStep(
          stepIndex =
            stepIndex,
          graph =
            graph,
          console =
            console
        )

      if (strategyOutcome.isInstanceOf[Conclude[V, L]]) {
        strategy.onConclusion(
          stepIndex =
            stepIndex,
          graph =
            graph,
          console =
            console
        )

        //TODO! Here, if the strategy is not an instance of Two-opt, ask whether Two-opt should be run!
      }

      strategyOutcome
    })
  }

  override protected def printSnapshot(): Unit = {
    strategy.foreach(strategy => {
      console.writeln(
        "Tour vertexes",
        strategy.tourVertexes
      )

      console.writeln()

      console.writeln(
        "Overall tour length",
        strategy
          .tourEdges
          .toList
          .map(_.weight)
          .sum
      )
    })
  }

  override protected def printConclusion(): Unit = {
    printSnapshot()
  }

  override def hasInPartialSolution(vertex: V): Boolean =
    strategy
      .exists(_.hasInPartialSolution(vertex))

  override def hasInPartialSolution(link: L): Boolean =
    strategy
      .exists(_.hasInPartialSolution(link))

  override def hasInConclusion(vertex: V): Boolean =
    strategy
      .exists(_.hasInConclusion(vertex))

  override def hasInConclusion(link: L): Boolean =
    strategy
      .exists(_.hasInConclusion(link))

  def getLabel(vertex: V): String =
    strategy
      .map(_.getLabel(vertex))
      .getOrElse(vertex.name)
}
