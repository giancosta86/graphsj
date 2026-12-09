package info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoopt

import info.gianlucacosta.graphsj.scenarios.tsp.{TspStrategy, TspStrategyFactory}

class TwoOptFactory extends TspStrategyFactory {
  override val name: String =
    TwoOpt.StrategyName

  override def createStrategy(): TspStrategy =
    new TwoOpt
}
