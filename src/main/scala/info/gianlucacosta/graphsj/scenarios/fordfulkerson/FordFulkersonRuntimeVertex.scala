package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeVertex

class FordFulkersonRuntimeVertex(algorithm: FordFulkersonAlgorithm)
  extends ClassicRuntimeVertex(algorithm)
{
  override def label: String = {
    val labelBuilder =
      new StringBuilder

    labelBuilder.append(name)

    algorithm
      .getTag(this)
      .foreach(tag => {
        labelBuilder.append("\n")

        labelBuilder.append(tag)

        if (algorithm.isExplored(this)) {
          labelBuilder.append("*")
        }
      })

    labelBuilder.toString()
  }
}
