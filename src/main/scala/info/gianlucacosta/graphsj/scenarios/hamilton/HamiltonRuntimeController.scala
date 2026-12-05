package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.eighthbridge.fx.linknodes.plain.PlainLinkNode
import info.gianlucacosta.eighthbridge.fx.{LinkHandle, LinkNode, VisualLink}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeController
import scalafx.geometry.Point2D

class HamiltonRuntimeController
  extends ClassicRuntimeController
{
  override def createLinkNode(link: VisualLink): LinkNode =
    new PlainLinkNode(graphCanvas, link)
}
