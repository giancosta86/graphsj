package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.fx.controllers.editing.{EditLinkWeight, EditVertexName}
import info.gianlucacosta.eighthbridge.fx.controllers.primitive.SingleLink
import info.gianlucacosta.graphsj.sdk.classic.ClassicWeightedLink
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignLink, ClassicDesignVertex, ClassicVertexNamingController}

class TspDesignController
  extends ClassicVertexNamingController
    with EditVertexName
    with EditLinkWeight
    with SingleLink {

  override protected def createVertex(): ClassicDesignVertex =
    new ClassicDesignVertex

  override protected def createLink(): ClassicDesignLink =
    new ClassicDesignEdge
      with ClassicWeightedLink
}
