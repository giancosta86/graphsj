package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex

class FordFulkersonRuntimeVertex(algorithm: FordFulkersonAlgorithm)
  extends ClassicRuntimeVertex(algorithm)
{
  override def label: String =
    "DODO"
}
