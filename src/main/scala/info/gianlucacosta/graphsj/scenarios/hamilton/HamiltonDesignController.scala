package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.eighthbridge.fx.controllers.editing.EditVertexName
import info.gianlucacosta.eighthbridge.fx.linknodes.plain.PlainLinkNode
import info.gianlucacosta.eighthbridge.fx.{LinkNode, VisualLink}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignController, ClassicDesignLink, ClassicDesignVertex, ClassicVertexNamingController}

class HamiltonDesignController extends ClassicVertexNamingController
  with EditVertexName {
  override protected def createVertex(): ClassicDesignVertex =
    new ClassicDesignVertex

  override protected def createLink(): ClassicDesignLink =
    new ClassicDesignArc

  override def createLinkNode(link: VisualLink): LinkNode =
    new PlainLinkNode(graphCanvas, link)
}
