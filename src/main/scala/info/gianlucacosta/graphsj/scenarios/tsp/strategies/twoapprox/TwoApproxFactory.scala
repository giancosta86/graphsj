package info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoapprox

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy, TspStrategyFactory}

class TwoApproxFactory extends TspStrategyFactory {
  override val name: String =
    TwoApprox.StrategyName

  override def createStrategy(startVertex: TspAlgorithm#V): TspStrategy =
    new TwoApprox(startVertex)
}
