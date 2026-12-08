package info.gianlucacosta.graphsj.scenarios.tsp.strategies.nearestneighbor

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy}
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, GoOn}

object NearestNeighbor {
  val StrategyName: String =
    "Nearest neighbor (NN)"
}

class NearestNeighbor extends TspStrategy {
  override def onInit(graph: G, console: OutputConsole, startVertex: V): TspAlgorithm#Outcome =
    GoOn()

  override def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome =
    Cancel()

  override def tourVertexes: List[V] =
    Nil

  override def tourEdges: List[L] =
    Nil
}
