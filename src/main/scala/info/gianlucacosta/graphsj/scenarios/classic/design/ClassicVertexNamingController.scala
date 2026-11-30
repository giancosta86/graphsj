package info.gianlucacosta.graphsj.scenarios.classic.design

import info.gianlucacosta.eighthbridge.core.facets.HasNameSettable
import info.gianlucacosta.eighthbridge.fx.controllers.creation.CreateVertexWithName
import scalafx.geometry.Point2D

trait ClassicVertexNamingController
  extends ClassicDesignController
    with CreateVertexWithName
  {
    override type V <:
      ClassicDesignVertex with HasNameSettable

    override protected def createNamedVertex(center: Point2D, name: String): V =
      vertexClass
        .newInstance()
        .setCenter(center)
        .setName(name)
}
