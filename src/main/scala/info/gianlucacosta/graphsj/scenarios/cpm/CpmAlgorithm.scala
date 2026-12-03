package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, GoOn}
import info.gianlucacosta.graphsj.sdk.classic.design.ClassicDesignVertex
import info.gianlucacosta.graphsj.sdk.classic.runtime.{ClassicRuntimeArc, ClassicRuntimeLink, ClassicRuntimeVertex}

class CpmAlgorithm(verbose: Boolean)
  extends ClassicAlgorithm(verbose)
{
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    CpmDesignArc

  override type V =
    CpmRuntimeVertex

  override type L =
    ClassicRuntimeArc

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new CpmRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeArc(this)

  override protected def checkRequirements(): Unit = {
    super.checkRequirements()

    require(
      graph.rootVertexes.size == 1,
      "There must be exactly one root vertex in the graph!"
    )

    require(
      graph.leafVertexes.size == 1,
      "There must be exactly one leaf vertex in the graph!"
    )
  }

  override protected def onInit(): Outcome =
    GoOn()

  override protected def onMainStep(): Outcome =
    Cancel()
}
