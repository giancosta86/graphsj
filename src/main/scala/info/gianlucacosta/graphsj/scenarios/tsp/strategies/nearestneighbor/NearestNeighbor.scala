package info.gianlucacosta.graphsj.scenarios.tsp.strategies.nearestneighbor

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy}
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, GoOn}

object NearestNeighbor {
  val StrategyName: String =
    "Nearest neighbor (NN)"
}

class NearestNeighbor extends TspStrategy {
  override def onInit(graph: G, startVertex: V): TspAlgorithm#Outcome =
    GoOn()

  override def onMainStep(): TspAlgorithm#Outcome =
    Cancel()

  override def tourVertexes: List[V] =
    Nil

  override def tourLinks: List[L] =
    Nil
}
