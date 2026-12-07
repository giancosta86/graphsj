package info.gianlucacosta.graphsj.scenarios.tsp

trait TspStrategy {
  val name: String

  def onInit(): TspAlgorithm#Outcome

  def onMainStep(): TspAlgorithm#Outcome
}
