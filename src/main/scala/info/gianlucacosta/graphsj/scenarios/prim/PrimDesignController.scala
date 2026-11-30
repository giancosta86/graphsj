package info.gianlucacosta.graphsj.scenarios.prim

import info.gianlucacosta.eighthbridge.fx.VisualVertex
import info.gianlucacosta.eighthbridge.fx.controllers.creation.CreateVertexWithName
import info.gianlucacosta.eighthbridge.fx.controllers.editing.{EditLinkWeight, EditVertexName}
import info.gianlucacosta.graphsj.scenarios.classic.ClassicWeightedLink
import info.gianlucacosta.graphsj.scenarios.classic.design.{ClassicDesignController, ClassicDesignEdge, ClassicDesignLink, ClassicDesignVertex, ClassicVertexNamingController}
import scalafx.geometry.Point2D

class PrimDesignController
  extends ClassicVertexNamingController
  with EditVertexName
  with EditLinkWeight {

  override protected def createVertex(): ClassicDesignVertex =
    new ClassicDesignVertex

  override protected def createLink(): ClassicDesignLink =
    new ClassicDesignEdge
      with ClassicWeightedLink
}
