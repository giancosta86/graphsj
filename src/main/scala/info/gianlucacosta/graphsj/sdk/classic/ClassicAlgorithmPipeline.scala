package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignLink, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.{ClassicRuntimeLink, ClassicRuntimeVertex}

class ClassicAlgorithmPipeline(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignV <:
    ClassicDesignVertex

  override type DesignL <:
    ClassicDesignLink

  override type V <:
    ClassicRuntimeVertex

  override type L <:
    ClassicRuntimeLink

  override protected def createRuntimeVertex(designVertex: DesignV): V = ???

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L = ???

  override protected def onInit(graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = ???

  override protected def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): ClassicAlgorithmStepOutcome[V, L] = ???
}
