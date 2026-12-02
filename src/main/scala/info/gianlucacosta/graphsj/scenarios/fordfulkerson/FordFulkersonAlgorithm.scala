package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeArc
import info.gianlucacosta.graphsj.sdk.classic.{ClassicAlgorithm, ClassicAlgorithmStepOutcome, ClassicWeightedLink, GoOn}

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

  override protected def onInit(): Outcome = ???

  override protected def onMainStep(): Outcome = {
    stepIndex % 3 match {
      case 1 =>
        updateLabels()

      case 2 =>
        findAugmentingPaths()

      case 0 =>
        updateFlow()
    }
  }

  private def updateLabels(): Outcome =
    GoOn(graph)

  private def findAugmentingPaths(): Outcome = {
    GoOn(graph)
  }

  private def updateFlow(): Outcome = {
    GoOn(graph)
  }
}
