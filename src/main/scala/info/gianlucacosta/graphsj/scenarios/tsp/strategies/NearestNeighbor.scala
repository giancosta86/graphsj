package info.gianlucacosta.graphsj.scenarios.tsp.strategies

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy}
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, GoOn}

class NearestNeighbor extends TspStrategy {
  override val name: String =
    "Nearest neighbor (NN)"

  override def onInit(): TspAlgorithm#Outcome =
    GoOn()

  override def onMainStep(): TspAlgorithm#Outcome =
    Cancel()
}
