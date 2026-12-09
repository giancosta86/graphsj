package info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoapprox

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy}
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, GoOn}
import info.gianlucacosta.helios.collections.SmartFormat._

object TwoApprox {
  val StrategyName: String =
    "SST-based Two-Approx"
}

class TwoApprox extends TspStrategy {
  private var reversedTourVertexes: List[V] =
    Nil

  private var _tourEdges: Set[L] =
    Set()

  private var startVertex: V =
    _

  private var treeEdges: Set[L] =
    _

  private var beforeMainSteps: Boolean =
    true

  override def onInit(graph: G, console: OutputConsole, startVertex: V): TspAlgorithm#Outcome = {
    this.startVertex =
      startVertex

    treeEdges =
      graph
        .getPrimSst(startVertex)
        .get

    //TODO! Create two overloads for toAnchorStrings() - one for Seq, one for Set; then, simplify its downstream calls
    console.writeln()
    console.writeln(s"Prim SST edges: ${treeEdges.toAnchorStrings(graph).toSet.toSmartString}")
    console.writeln()

    GoOn()
  }

  override def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome = {
    beforeMainSteps =
      false

    Cancel()
  }

  override def tourVertexes: List[V] =
    reversedTourVertexes
      .reverse

  override def tourEdges: Set[L] = {
    if (beforeMainSteps)
      treeEdges
    else
      _tourEdges
  }
}
