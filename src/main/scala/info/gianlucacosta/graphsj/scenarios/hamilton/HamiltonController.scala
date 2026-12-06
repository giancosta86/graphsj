package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.eighthbridge.fx.linknodes.plain.PlainLinkNode
import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, LinkNode, VisualLink}

trait HamiltonController extends GraphCanvasController {
  override def createLinkNode(link: VisualLink): LinkNode =
    new PlainLinkNode(graphCanvas, link)
}
