package info.gianlucacosta.graphsj.scenarios.tsp

trait TspStrategyFactory {
  val name: String

  def createStrategy(startVertex: TspAlgorithm#V): TspStrategy

  override def toString: String =
    name
}
