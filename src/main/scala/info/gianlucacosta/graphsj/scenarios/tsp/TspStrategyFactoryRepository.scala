package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.graphsj.scenarios.tsp.strategies.multifragment.MultiFragmentFactory
import info.gianlucacosta.graphsj.scenarios.tsp.strategies.nearestneighbor.NearestNeighborFactory

object TspStrategyFactoryRepository {
  val strategyFactories: List[TspStrategyFactory] =
    List(
      new NearestNeighborFactory,
      new MultiFragmentFactory
    )
}
