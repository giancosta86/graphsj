package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoopt.TwoOpt
import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithmStepOutcome.OptionExtensions
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.{ClassicAlgorithm, ClassicUndirectedAlgorithm, ClassicWeightedLink, GoOn, Succeed}
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

class TspAlgorithm(verbose: Boolean) extends ClassicUndirectedAlgorithm(verbose) {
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

  private var startVertex: V =
    _

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new TspRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new TspRuntimeEdge(this)

  override protected def handleInit(): Outcome = {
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
            this.startVertex =
              startVertex

            val strategy =
              strategyFactory.createStrategy()

            val strategyInitOutcome = {
              this.strategy =
                Some(strategy)

              strategy
                .handleInit(
                  graph=
                    actualGraph,
                  console =
                    console,
                  startVertex=
                    startVertex
                  )
            }

            if (strategyInitOutcome.canProceed) {
              printSnapshot()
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

  override protected def handleMainStep(): Outcome = {
    strategy.mapToOutcome(strategy => {
      val strategyOutcome =
        strategy.handleMainStep(
          stepIndex =
            stepIndex,
          graph =
            graph,
          console =
            console
        )

      if (strategyOutcome.isInstanceOf[Succeed[V, L]]) {
        strategy.onSuccess(
          stepIndex =
            stepIndex,
          graph =
            graph,
          console =
            console
        )

        val startTwoOptOutcome =
          tryToRunTwoOptPostProcessing()

        if (startTwoOptOutcome.isInstanceOf[GoOn[V, L]]) {
          printStepEnd()

          printSnapshot()

          console.writeln()
        }

        startTwoOptOutcome
      } else {
        if (strategyOutcome.canProceed) {
          printStepEnd()

          printSnapshot()

          console.writeln()
        }

        strategyOutcome
      }
    })
  }

  private def tryToRunTwoOptPostProcessing(): Outcome = {
    strategy.mapToOutcome(strategy => {
      if (!strategy.isInstanceOf[TwoOpt]) {
        InputDialogs.askYesNoCancel(
          header =
            TspScenario.Name,
          message =
            "A feasible tour was found! Would you like to run the Two-Opt strategy to optimize it?"
        ).mapToOutcome(shouldRunTwoOpt => {
          if (shouldRunTwoOpt) {
            setupTwoOptPostProcessor()

            console.writeln()
            console.writeln("The Two-Opt postprocessor is ready!")
            console.writeln()

            GoOn()
          } else
            Succeed()
        })
      } else
        Succeed()
    })
  }

  private def setupTwoOptPostProcessor(): Unit = {
    strategy.foreach(strategy => {
      val twoOpt =
        new TwoOpt(
          initialTourVertexes =
            strategy.tourVertexes,
          initialTourEdges =
            strategy.tourEdges
        )

      twoOpt.handleInit(
        graph =
          graph,
        console =
          console,
        startVertex =
          startVertex
      )

      this.strategy =
        Some(twoOpt)
    })
  }

  private def printSnapshot(): Unit = {
    strategy.foreach(strategy => {
      val pathKind =
        if (strategy.tourEdges.size == graph.vertexes.size)
          "Tour"
        else
          "Path"

      console.writeln(
        s"${pathKind} vertexes",
        strategy.tourVertexes.map(_.name)
      )

      console.writeln()

      console.writeln(
        s"${pathKind} edges",
        strategy
          .tourEdges
          .map(_.toAnchorString(graph))
      )

      console.writeln()

      console.writeln(
        s"${pathKind} length",
        strategy
          .tourEdges
          .totalWeight
      )
    })
  }

  override protected def onSuccess(): Unit = {
    super.onSuccess()

    printSnapshot()
  }

  override def hasInPartialSolution(vertex: V): Boolean =
    strategy
      .exists(_.tourVertexes.contains(vertex))

  override def hasInPartialSolution(link: L): Boolean =
    strategy
      .exists(_.tourEdges.contains(link))

  def getLabel(vertex: V): String =
    strategy
      .map(_.getLabel(vertex))
      .getOrElse(vertex.name)
}
