package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.graphsj.scenarios.tsp.strategies.multifragment.MultiFragmentFactory
import info.gianlucacosta.graphsj.scenarios.tsp.strategies.nearestneighbor.NearestNeighborFactory
import info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoapprox.TwoApproxFactory
import info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoopt.TwoOptFactory

object TspStrategyFactoryRepository {
  val strategyFactories: List[TspStrategyFactory] =
    List(
      //TODO!
      /*new NearestNeighborFactory,
      new MultiFragmentFactory,
      new TwoOptFactory,*/
      new TwoApproxFactory
    )
}
