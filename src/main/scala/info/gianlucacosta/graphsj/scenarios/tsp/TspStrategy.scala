package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.core.Graph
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

  def onConclusion(stepIndex: Int, graph: G, console: OutputConsole): Unit = {}

  def tourVertexes: List[V]

  def tourEdges: Set[L]

  def hasInPartialSolution(vertex: V): Boolean =
    tourVertexes
      .contains(vertex)

  def hasInPartialSolution(link: L): Boolean =
    tourEdges
      .contains(link)

  def hasInConclusion(vertex: V): Boolean =
    hasInPartialSolution(vertex)

  def hasInConclusion(link: L): Boolean =
    hasInPartialSolution(link)

  def getLabel(vertex: V): String =
    vertex.name
}
