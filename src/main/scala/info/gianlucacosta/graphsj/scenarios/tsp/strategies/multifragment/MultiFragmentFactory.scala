package info.gianlucacosta.graphsj.scenarios.tsp.strategies.multifragment

import info.gianlucacosta.graphsj.scenarios.tsp.{TspStrategy, TspStrategyFactory}

class MultiFragmentFactory extends TspStrategyFactory {

  override val name: String =
    MultiFragment.StrategyName

  override def createStrategy(): TspStrategy =
    new MultiFragment
}
