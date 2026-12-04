package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.eighthbridge.fx.controllers.primitive.SingleLink
import info.gianlucacosta.eighthbridge.fx.vertexnodes.plain.PlainVertexNode
import info.gianlucacosta.eighthbridge.fx.{VertexNode, VisualLink, VisualVertex}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignController, ClassicDesignLink, ClassicDesignVertex}
import info.gianlucacosta.helios.fx.dialogs.{Alerts, InputDialogs}

class CpmDesignController
  extends ClassicDesignController
    with SingleLink {
  override protected def createVertex(): ClassicDesignVertex =
    new ClassicDesignVertex

  override protected def createLink(): ClassicDesignLink =
    new CpmDesignArc

  override def createVertexNode(vertex: VisualVertex): VertexNode =
    new PlainVertexNode(graphCanvas, vertex)

  override def editLink(link: VisualLink): Unit = {
    val cpmArc =
      link.asInstanceOf[CpmDesignArc]

    getUpdatedActivity(cpmArc.activity)
      .foreach(updatedActivity => {
        val duplicatedName: Boolean =
          updatedActivity.exists(updatedActivity =>
            graph
              .links
              .filter(
                _
                  .asInstanceOf[CpmDesignArc]
                  .activity
                  .map(_.name)
                  .getOrElse("") == updatedActivity.name
              )
              .exists(_ != cpmArc)
          )

        if (duplicatedName) {
          Alerts.showWarning("Another activity having the same name already exists!")
        } else {
          val updatedArc =
            cpmArc.setActivity(updatedActivity)

          graph =
            graph.updateLink(updatedArc)
        }
      })
  }

  private def getUpdatedActivity(initialActivity: Option[Activity]): Option[Option[Activity]] = {
    val (initialName, initialDuration): (String, Weight) =
      initialActivity
        .map(activity =>
          activity.name -> activity.duration
        )
        .getOrElse(
          ("", 0)
        )

    askForName(initialName) match {
      case Some(updatedName) =>
        if (updatedName.nonEmpty) {
          askForDuration(initialDuration) match {
            case Some(updatedDuration) =>
              if (updatedDuration > 0) {
                Some(
                  Some(
                    Activity(updatedName, updatedDuration)
                  )
                )
              } else
                Some(None)

            case None =>
              None
          }
        } else
          Some(None)

      case None =>
        None
    }
  }

  private def askForName(initialName: String): Option[String] =
    InputDialogs.askForString(
      header =
        "Edit link...",
      message =
        "Activity name (or empty):",
      initialValue =
        initialName
    )

  private def askForDuration(initialDuration: Weight): Option[Weight] =
    InputDialogs.askForDouble(
      header =
        "Edit link...",
      message =
        "Activity duration:",
      initialValue =
        initialDuration
    )
}
