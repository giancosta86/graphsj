package info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoopt

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy, TspStrategyFactory}

class TwoOptFactory extends TspStrategyFactory {
  override val name: String =
    TwoOpt.StrategyName

  override def createStrategy(startVertex: TspAlgorithm#V): TspStrategy =
    new TwoOpt(startVertex)
}
