package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.eighthbridge.fx.controllers.editing.{EditLinkWeight, EditVertexName}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignEdge, ClassicDesignLink, ClassicDesignVertex, ClassicVertexNamingController}
import info.gianlucacosta.graphsj.sdk.classic.ClassicWeightedLink

class SppDesignController
  extends ClassicVertexNamingController
    with EditVertexName
    with EditLinkWeight {

  override protected def createVertex(): ClassicDesignVertex =
    new ClassicDesignVertex

  override protected def createLink(): ClassicDesignLink =
    new ClassicDesignArc
      with ClassicWeightedLink
}
