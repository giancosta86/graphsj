package info.gianlucacosta.graphsj.scenarios.classic

import info.gianlucacosta.eighthbridge.core.Graph
import info.gianlucacosta.eighthbridge.fx.VisualGraph
import info.gianlucacosta.graphsj.scenarios.classic.design.{ClassicDesignLink, ClassicDesignVertex}
import info.gianlucacosta.graphsj.scenarios.classic.runtime.{ClassicRuntimeLink, ClassicRuntimeVertex}
import info.gianlucacosta.graphsj.sdk.ouputconsoles.BufferedOutputConsole
import info.gianlucacosta.graphsj.sdk.{Algorithm, OutputConsole}
import info.gianlucacosta.helios.fx.dialogs.{Alerts, InputDialogs}

abstract class ClassicAlgorithm(protected val verbose: Boolean) extends Algorithm {
  type DesignV <:
    ClassicDesignVertex

  type DesignL <:
    ClassicDesignLink

  final type DesignG =
    Graph[DesignV, DesignL]

  type V <:
    ClassicRuntimeVertex

  type L <:
    ClassicRuntimeLink

  final type G =
    Graph[V, L]

  private var _canceled: Boolean =
    false

  def canceled: Boolean =
    _canceled

  private var _conclusionReached: Boolean =
    false

  def conclusionReached: Boolean =
    _conclusionReached

  override def runStep(stepIndex: Int, graph: VisualGraph, console: OutputConsole): (VisualGraph, Boolean) = {
    try {
      val stepOutcome: ClassicAlgorithmStepOutcome[V, L] =
        stepIndex match {
          case 0 =>
            runInitStep(graph, console)

          case _ =>
            runMainStep(stepIndex, graph, console)
        }

      stepOutcome match {
        case Conclude(_) =>
          handleConclusion(stepIndex, graph, console)

        case Cancel(_) =>
          handleCancellation(stepIndex, graph, console)

        case _ =>
          // Just do nothing
      }

      stepOutcome.toStepResult
    } catch {
      case e: Exception =>
        handleException(console, e)

        (graph, false)
    }
  }

  private def runInitStep(graph: VisualGraph, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
    val runtimeGraph: G =
      createRuntimeGraph(graph.downcast)

    checkRequirements(runtimeGraph)

    val initOutcome =
      onInit(runtimeGraph, console)

    if (initOutcome.canProceed && verbose) {
      {
        val virtualConsole =
          new BufferedOutputConsole

        printLegend(initOutcome.graph, virtualConsole)

        virtualConsole.withNonEmptyText(text => {
          console.writeHeader("Legend")
          console.writeln()
          console.write(text)
          console.writeln()
        })
      }

      {
        val virtualConsole =
          new BufferedOutputConsole

        printAfterInit(initOutcome.graph, virtualConsole)

        virtualConsole.withNonEmptyText(text => {
          console.writeln()
          console.writeHeader("Before step 1")
          console.writeln()
          console.write(text)
          console.writeln()
        })
      }
    }

    initOutcome
  }

  protected def createRuntimeGraph(designGraph: DesignG): G =
    designGraph
      .mapWithFacetsTo(
        targetVertexCreator =
            createRuntimeVertex,
        targetLinkCreator =
            createRuntimeLink
      )

  protected def createRuntimeVertex(designVertex: DesignV): V

  protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L

  protected def checkRequirements(graph: G): Unit = {
    require(
      graph.nonEmpty,
      "The graph cannot be empty!"
    )

    require(
      graph.isolatedVertexes.isEmpty,
      "The graph must not have isolated vertexes!"
    )
  }

  protected def onInit(graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L]

  protected def printLegend(graph: G, console: OutputConsole): Unit = {}

  protected def printAfterInit(graph: G, console: OutputConsole): Unit = {
    printGraphSnapshot(0, graph, console)
  }

  protected def printGraphSnapshot(stepIndex: Int, graph: G, console: OutputConsole): Unit = {
    console.writeln()
    console.writeln("Vertex labels:")
    console.writeln()

    graph
      .vertexes
      .toList
      .sortBy(_.name)
      .foreach(vertex => {
        console.writeln(s"* ${vertex.name} --> ${vertex.label}")
      })
  }

  private def runMainStep(stepIndex: Int, graph: VisualGraph, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
    if (verbose) {
      console.writeln()
      console.writeHeader("Step " + stepIndex);
      console.writeln();
    }

    val mainStepOutcome =
      onMainStep(stepIndex, graph.downcast, console)

    if (mainStepOutcome.canProceed && verbose) {
      val virtualConsole =
        new BufferedOutputConsole

      printAfterMainStep(stepIndex, mainStepOutcome.graph, virtualConsole)

      virtualConsole.withNonEmptyText(text => {
        console.writeln("At the end of the step:")
        console.writeln()
        console.write(text)
        console.writeln()
      })
    }

    mainStepOutcome
  }

  protected def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L]

  protected def printAfterMainStep(stepIndex: Int, graph: G, console: OutputConsole): Unit = {
    printGraphSnapshot(stepIndex, graph, console)
  }

  private def handleCancellation(stepIndex: Int, graph: VisualGraph, console: OutputConsole): Unit = {
    _canceled =
      true

    console.writeln()
    console.writeln("*** ALGORITHM CANCELED ***")

    onCancellation(stepIndex, graph.downcast, console)
  }

  protected def onCancellation(stepIndex: Int, graph: G, console: OutputConsole): Unit = {}

  private def handleConclusion(stepIndex: Int, graph: VisualGraph, console: OutputConsole): Unit = {
    _conclusionReached =
      true

    onConclusion(stepIndex, graph.downcast, console)

    val virtualConsole =
      new BufferedOutputConsole

    printConclusion(stepIndex, graph.downcast, virtualConsole)

    virtualConsole.withNonEmptyText(text => {
      console.writeln()
      console.writeHeader("Conclusion")
      console.writeln()
      console.write(text)
    })
  }

  protected def onConclusion(stepIndex: Int, graph: G, console: OutputConsole): Unit = {}

  protected def printConclusion(stepIndex: Int, graph: G, console: OutputConsole): Unit = {}

  private def handleException(console: OutputConsole, exception: Exception): Unit = {
    console.writeln()
    console.writeln("*** ERROR WHILE RUNNING THE ALGORITHM ***")
    console.writeln()

    val message =
      Option(exception.getMessage)
        .getOrElse("")

    console.writeln(message)

    Alerts.showWarning(
      header =
        "Error while running the algorithm",
      message =
        message
    )

    System.err.println()
    System.err.println("EXCEPTION HANDLED:")
    exception.printStackTrace(System.err)
    System.err.println()
  }

  def hasInPartialSolution(vertex: V): Boolean =
    false

  def hasInPartialSolution(link: L): Boolean =
    false

  def hasInConclusion(vertex: V): Boolean =
    hasInPartialSolution(vertex)

  def hasInConclusion(link: L): Boolean =
    hasInPartialSolution(link)

  protected def askForVertex(vertexPool: Set[V], message: String): Option[V] = {
    vertexPool.size match {
      case 0 =>
        None

      case 1 =>
        Some(vertexPool.head)

      case _ =>
        val sortedVertexes: List[V] =
          vertexPool
            .toList
            .sortBy(_.name)

        InputDialogs.askForItem(
          message=
            message,
          items=
            sortedVertexes
        )
    }
  }

  protected def askForStartVertex(graph: G): Option[V] =
    askForVertex(
      vertexPool =
        graph.vertexes,
      message =
        "Please, choose the start vertex:"
    )
}
