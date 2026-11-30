package info.gianlucacosta.graphsj.scenarios.classic.design

import info.gianlucacosta.eighthbridge.fx.VisualVertex
import info.gianlucacosta.eighthbridge.fx.controllers.bundles.StructuralEditing
import info.gianlucacosta.graphsj.scenarios.classic.ClassicControllerBase
import scalafx.geometry.Point2D

trait ClassicDesignController
  extends ClassicControllerBase
  with StructuralEditing {

  override def addVertex(center: Point2D): Unit = {
    val newVertex =
      createVertex()
        .setCenter(center)

    graph =
      graph.addVertex(newVertex)
  }

  protected def createVertex(): ClassicDesignVertex

  override def addLink(sourceVertex: VisualVertex, targetVertex: VisualVertex): Unit = {
    val newLink =
      createLink()

    graph =
      graph.addLink(
        sourceVertex,
        targetVertex,
        newLink
      )
  }

  protected def createLink(): ClassicDesignLink
}