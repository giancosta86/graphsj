package info.gianlucacosta.graphsj.scenarios.tsp.strategies.nearestneighbor

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy, TspStrategyFactory}

class NearestNeighborFactory extends TspStrategyFactory {
  override val name: String =
    NearestNeighbor.StrategyName

  override def createStrategy(startVertex: TspAlgorithm#V): TspStrategy =
    new NearestNeighbor(startVertex)
}
