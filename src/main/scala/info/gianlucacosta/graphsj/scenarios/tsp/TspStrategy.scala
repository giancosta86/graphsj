package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.Graph
import info.gianlucacosta.graphsj.sdk.OutputConsole

abstract class TspStrategy(protected val startVertex: TspAlgorithm#V) {
  final type V =
    TspAlgorithm#V

  final type L =
    TspAlgorithm#L

  final type G =
    Graph[V, L]

  def handleInit(graph: G, console: OutputConsole): TspAlgorithm#Outcome

  def handleMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome

  def onSuccess(stepIndex: Int, graph: G, console: OutputConsole): Unit = {}

  def tourVertexes: List[V]

  def tourEdges: Set[L]

  def getLabel(vertex: V): String =
    vertex.name
}
