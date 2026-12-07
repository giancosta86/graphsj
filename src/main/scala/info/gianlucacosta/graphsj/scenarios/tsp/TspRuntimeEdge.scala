package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.graphsj.sdk.classic.ClassicWeightedLink
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeEdge

class TspRuntimeEdge(algorithm: TspAlgorithm)
  extends ClassicRuntimeEdge(algorithm)
    with ClassicWeightedLink
