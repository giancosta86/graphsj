package info.gianlucacosta.graphsj.scenarios.classic.design

import info.gianlucacosta.eighthbridge.fx.VisualVertex
import info.gianlucacosta.eighthbridge.fx.controllers.bundles.StructuralEditing
import info.gianlucacosta.graphsj.scenarios.classic.ClassicControllerBase
import info.gianlucacosta.graphsj.scenarios.prim.PrimDesignEdge
import scalafx.geometry.Point2D

//TODO! Should I introduce V and L into the ancestor controller, I could move a lot of this implementation, too
trait ClassicDesignController
  extends ClassicControllerBase
  with StructuralEditing {

  type V <:
    ClassicDesignVertex

  val vertexClass: Class[_ <: V]

  type L <:
    ClassicDesignLink

  val linkClass: Class[_ <: L]

  override def addVertex(center: Point2D): Unit = {
    val newVertex: V =
      vertexClass
        .newInstance()
        .setCenter(center)

    graph =
      graph.addVertex(newVertex)
  }

  override def addLink(sourceVertex: VisualVertex, targetVertex: VisualVertex): Unit = {
    val newLink =
      linkClass.newInstance()

    graph =
      graph.addLink(
        sourceVertex,
        targetVertex,
        newLink
      )
  }
}