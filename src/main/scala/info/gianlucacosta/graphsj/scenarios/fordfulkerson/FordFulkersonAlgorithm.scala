package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc
import info.gianlucacosta.graphsj.sdk.classic.{ClassicAlgorithm, ClassicAlgorithmStepOutcome, ClassicWeightedLink}

class FordFulkersonAlgorithm(verbose: Boolean)
  extends ClassicAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignArc with ClassicWeightedLink

  override type V =
    FordFulkersonRuntimeVertex

  override type L =
    ClassicRuntimeArc with ClassicWeightedLink

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new FordFulkersonRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeArc(this) with ClassicWeightedLink

  override protected def onInit(graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = ???

  override protected def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = ???
}
