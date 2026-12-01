package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.eighthbridge.fx.controllers.editing.{EditLinkWeight, EditVertexName}
import info.gianlucacosta.graphsj.scenarios.classic.ClassicWeightedLink
import info.gianlucacosta.graphsj.scenarios.classic.design.{ClassicDesignArc, ClassicDesignEdge, ClassicDesignLink, ClassicDesignVertex, ClassicVertexNamingController}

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
