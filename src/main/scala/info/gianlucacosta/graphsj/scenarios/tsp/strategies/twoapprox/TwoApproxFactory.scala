package info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoapprox

import info.gianlucacosta.graphsj.scenarios.tsp.{TspStrategy, TspStrategyFactory}

class TwoApproxFactory extends TspStrategyFactory {
  override val name: String =
    TwoApprox.StrategyName

  override def createStrategy(): TspStrategy =
    new TwoApprox
}
