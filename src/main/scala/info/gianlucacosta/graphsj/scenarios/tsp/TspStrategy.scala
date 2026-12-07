package info.gianlucacosta.graphsj.scenarios.tsp

trait TspStrategy {
  type V =
    TspAlgorithm#V

  type L =
    TspAlgorithm#L

  def onInit(): TspAlgorithm#Outcome

  def onMainStep(): TspAlgorithm#Outcome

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
