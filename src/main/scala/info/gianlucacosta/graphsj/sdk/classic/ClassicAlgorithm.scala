package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.eighthbridge.{DirectedGraph, Graph, UndirectedGraph}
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

  final type Outcome =
    ClassicAlgorithmStepOutcome[V, L]

  private var _canceled: Boolean =
    false

  def canceled: Boolean =
    _canceled

  private var _succeeded: Boolean =
    false

  def succeeded: Boolean =
    _succeeded

  private var _stepIndex: Int =
    -1

  def stepIndex: Int =
    _stepIndex

  private var _graph: G =
    _

  def graph: G =
    _graph

  private var _console: OutputConsole =
    _

  protected def console: OutputConsole =
    _console

  private def runWithVirtualConsole(methodUsingVirtualConsole: () => Unit)(nonEmptyTextHandler: String => Unit): Unit = {
    val actualConsole =
      _console

    val virtualConsole =
      new BufferedOutputConsole

    try {
      _console =
        virtualConsole

      methodUsingVirtualConsole()
    } finally {
      _console =
        actualConsole
    }

    virtualConsole.withNonEmptyText(nonEmptyTextHandler)
  }

  override def runStep(stepIndex: Int, graph: VisualGraph, console: OutputConsole): (VisualGraph, Boolean) = {
    _stepIndex =
      stepIndex

    _console =
      console

    try {
      val stepOutcome: Outcome =
        stepIndex match {
          case 0 =>
            _graph =
              createRuntimeGraph(graph.downcast)

            runInitStep()

          case _ =>
            _graph =
              graph.downcast

            runMainStep()
        }

      stepOutcome match {
        case Succeed(_) =>
          onSuccess()

        case Fail(_) =>
          onFailure()

        case Cancel(_) =>
          onCancellation()

        case _ =>
          // Just do nothing
      }

      (_graph, stepOutcome.hasNextStep)
    } catch {
      case e: Exception =>
        onException(e)

        (graph, false)
    }
  }

  private def runInitStep(): Outcome = {
    checkRequirements()

    val initOutcome =
      onInit()

    setFlagsFromOutcome(initOutcome)

    initOutcome.graph.foreach(updatedGraph =>
      _graph =
        updatedGraph
    )

    initOutcome
  }

  private def setFlagsFromOutcome(outcome: Outcome): Unit = {
    _succeeded =
      outcome.isInstanceOf[Succeed[_, _]]

    _canceled =
      outcome.isInstanceOf[Cancel[_, _]]
  }

  protected def createRuntimeGraph(designGraph: DesignG): G =
    designGraph
      .copyWithFacetsTo(
        targetGraph =
          createTargetGraph(designGraph),
        targetVertexCreator =
            createRuntimeVertex,
        targetLinkCreator =
            createRuntimeLink
      )

  protected def createTargetGraph(designGraph: DesignG): G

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

  protected def onInit(): Outcome

  protected def printVertexLabels(): Unit = {
    _console.writeln("Vertex labels:")
    _console.writeln()

    _graph
      .vertexes
      .toList
      .sortBy(_.name)
      .foreach(vertex => {
        _console.writeln(s"* ${vertex.name} --> ${vertex.label}")
      })
  }

  def printStepBeginning(): Unit = {
    console.writeSubHeader("At the beginning of the step")
    console.writeln()
  }

  def printStepEnd(): Unit = {
    console.writeSubHeader("At the end of the step")
    console.writeln()
  }

  private def runMainStep(): Outcome = {
    _console.writeln()
    _console.writeHeader("Step " + stepIndex);
    _console.writeln();

    val mainStepOutcome =
      onMainStep()

    setFlagsFromOutcome(mainStepOutcome)

    mainStepOutcome.graph.foreach(updatedGraph =>
      _graph =
        updatedGraph
    )

    mainStepOutcome
  }

  protected def onMainStep(): Outcome

  protected def onCancellation(): Unit = {
    _console.writeEmphasized("ALGORITHM CANCELED")
  }

  protected def onSuccess(): Unit = {
    console.writeHeader("SOLUTION")
    console.writeln()
  }

  protected def onFailure(): Unit = {
    console.writeEmphasized("NO SOLUTION CAN BE FOUND")
  }

  private def onException(exception: Exception): Unit = {
    _console.writeEmphasized("ERROR WHILE RUNNING THE ALGORITHM")

    val message =
      Option(exception.getMessage)
        .getOrElse("")

    _console.writeln(message)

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

  def hasInSolution(vertex: V): Boolean =
    hasInPartialSolution(vertex)

  def hasInSolution(link: L): Boolean =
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

  protected def askForStartAndStopVertex(): Option[(V, V)] = {
    val vertexes =
      graph.vertexes

    require(
      graph.vertexes.size >= 2,
      "There must be at lest 2 vertexes in the graph!"
    )

    askForStartVertex()
      .flatMap(startVertex => {
        val updatedVertexPool =
          vertexes - startVertex

        askForVertex(
          vertexPool =
            updatedVertexPool,
          message =
            "Please, choose the stop vertex:"
        )
          .map(stopVertex =>
            (startVertex, stopVertex)
          )
      })
  }
}
