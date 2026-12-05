package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, GoOn}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignLink, ClassicDesignVertex}

class HamiltonAlgorithm(verbose: Boolean)
  extends ClassicAlgorithm(verbose)
{
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignLink

  override type V =
    HamiltonRuntimeVertex

  override type L =
    HamiltonRuntimeArc

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new HamiltonRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new HamiltonRuntimeArc(this)

  override protected def onInit(): Outcome =
    GoOn()

  override protected def onMainStep(): Outcome =
    Cancel()
}
