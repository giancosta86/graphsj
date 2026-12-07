package info.gianlucacosta.graphsj.scenarios.tsp

trait TspStrategyFactory {
  val name: String

  def createStrategy(): TspStrategy

  override def toString: String =
    name
}
