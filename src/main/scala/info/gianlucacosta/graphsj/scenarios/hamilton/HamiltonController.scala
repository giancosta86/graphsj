package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.eighthbridge.fx.linknodes.plain.PlainLinkNode
import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, LinkNode, VisualLink}
import info.gianlucacosta.graphsj.sdk.classic.ClassicController

trait HamiltonController extends ClassicController {
  override def createLinkNode(link: VisualLink): LinkNode =
    new PlainLinkNode(graphCanvas, link)
}
