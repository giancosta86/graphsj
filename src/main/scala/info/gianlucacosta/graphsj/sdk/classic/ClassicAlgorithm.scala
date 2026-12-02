package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.eighthbridge.core.Graph
import info.gianlucacosta.eighthbridge.fx.VisualGraph
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignLink, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.{ClassicRuntimeLink, ClassicRuntimeVertex}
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

  private var _stepIndex: Int =
    -1

  def stepIndex: Int =
    _stepIndex

  private var _graph: G =
    _

  def graph: G =
    _graph

  override def runStep(stepIndex: Int, graph: VisualGraph, console: OutputConsole): (VisualGraph, Boolean) = {
    _stepIndex =
      stepIndex

    try {
      val stepOutcome: ClassicAlgorithmStepOutcome[V, L] =
        stepIndex match {
          case 0 =>
            _graph =
              createRuntimeGraph(graph.downcast)

            runInitStep(console)

          case _ =>
            runMainStep(console)
        }

      stepOutcome match {
        case Conclude(_) =>
          handleConclusion(console)

        case Cancel(_) =>
          handleCancellation(console)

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

  private def runInitStep(console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
    checkRequirements()

    val initOutcome =
      onInit(console)

    _graph =
      initOutcome.graph

    if (initOutcome.canProceed && verbose) {
      {
        val virtualConsole =
          new BufferedOutputConsole

        printLegend(virtualConsole)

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

        printAfterInit(virtualConsole)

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

  protected def checkRequirements(): Unit = {
    require(
      _graph.nonEmpty,
      "The graph cannot be empty!"
    )

    require(
      _graph.isolatedVertexes.isEmpty,
      "The graph must not have isolated vertexes!"
    )
  }

  protected def onInit(console: OutputConsole): ClassicAlgorithmStepOutcome[V, L]

  protected def printLegend(console: OutputConsole): Unit = {}

  protected def printAfterInit(console: OutputConsole): Unit = {
    printGraphSnapshot(console)
  }

  protected def printGraphSnapshot(console: OutputConsole): Unit = {
    console.writeln()
    console.writeln("Vertex labels:")
    console.writeln()

    _graph
      .vertexes
      .toList
      .sortBy(_.name)
      .foreach(vertex => {
        console.writeln(s"* ${vertex.name} --> ${vertex.label}")
      })
  }

  private def runMainStep(console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = {
    if (verbose) {
      console.writeln()
      console.writeHeader("Step " + stepIndex);
      console.writeln();
    }

    val mainStepOutcome =
      onMainStep(console)

    _graph =
      mainStepOutcome.graph

    if (mainStepOutcome.canProceed && verbose) {
      val virtualConsole =
        new BufferedOutputConsole

      printAfterMainStep(virtualConsole)

      virtualConsole.withNonEmptyText(text => {
        console.writeln("At the end of the step:")
        console.writeln()
        console.write(text)
        console.writeln()
      })
    }

    mainStepOutcome
  }

  protected def onMainStep(console: OutputConsole): ClassicAlgorithmStepOutcome[V, L]

  protected def printAfterMainStep(console: OutputConsole): Unit = {
    printGraphSnapshot(console)
  }

  private def handleCancellation(console: OutputConsole): Unit = {
    _canceled =
      true

    console.writeln()
    console.writeln("*** ALGORITHM CANCELED ***")

    onCancellation(console)
  }

  protected def onCancellation(console: OutputConsole): Unit = {}

  private def handleConclusion(console: OutputConsole): Unit = {
    _conclusionReached =
      true

    onConclusion(console)

    val virtualConsole =
      new BufferedOutputConsole

    printConclusion(virtualConsole)

    virtualConsole.withNonEmptyText(text => {
      console.writeln()
      console.writeHeader("Conclusion")
      console.writeln()
      console.write(text)
    })
  }

  protected def onConclusion(console: OutputConsole): Unit = {}

  protected def printConclusion(console: OutputConsole): Unit = {}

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

  protected def askForStartVertex(): Option[V] =
    askForVertex(
      vertexPool =
        _graph.vertexes,
      message =
        "Please, choose the start vertex:"
    )
}
