package info.gianlucacosta.graphsj.scenarios.tsp.strategies.nearestneighbor

import info.gianlucacosta.graphsj.scenarios.tsp.{TspStrategy, TspStrategyFactory}

class NearestNeighborFactory extends TspStrategyFactory {
  override val name: String =
    NearestNeighbor.StrategyName

  override def createStrategy(): TspStrategy =
    new NearestNeighbor
}
