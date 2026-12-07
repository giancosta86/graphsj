package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.core.Graph

trait TspStrategy {
  final type V =
    TspAlgorithm#V

  final type L =
    TspAlgorithm#L

  final type G =
    Graph[V, L]

  def onInit(graph: G, startVertex: V): TspAlgorithm#Outcome

  def onMainStep(): TspAlgorithm#Outcome

  def printSnapshot(): Unit = {}

  def tourVertexes: List[V]

  def tourLinks: List[L]

  def hasInPartialSolution(vertex: V): Boolean =
    tourVertexes
      .contains(vertex)

  def hasInPartialSolution(link: L): Boolean =
    tourLinks
      .contains(link)

  def hasInConclusion(vertex: V): Boolean =
    hasInPartialSolution(vertex)

  def hasInConclusion(link: L): Boolean =
    hasInPartialSolution(link)

  def getLabel(vertex: V): String =
    vertex.name
}
