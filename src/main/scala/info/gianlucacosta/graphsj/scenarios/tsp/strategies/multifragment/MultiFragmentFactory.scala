package info.gianlucacosta.graphsj.scenarios.tsp.strategies.multifragment

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy, TspStrategyFactory}

class MultiFragmentFactory extends TspStrategyFactory {

  override val name: String =
    MultiFragment.StrategyName

  override def createStrategy(startVertex: TspAlgorithm#V): TspStrategy =
    new MultiFragment(startVertex)
}
