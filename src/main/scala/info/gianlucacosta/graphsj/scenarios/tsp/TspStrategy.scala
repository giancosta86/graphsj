package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.Graph
import info.gianlucacosta.graphsj.sdk.OutputConsole

trait TspStrategy {
  final type V =
    TspAlgorithm#V

  final type L =
    TspAlgorithm#L

  final type G =
    Graph[V, L]

  def onInit(graph: G, console: OutputConsole, startVertex: V): TspAlgorithm#Outcome

  def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome

  def onSuccess(stepIndex: Int, graph: G, console: OutputConsole): Unit = {}

  def tourVertexes: List[V]

  def tourEdges: Set[L]

  def getLabel(vertex: V): String =
    vertex.name
}
