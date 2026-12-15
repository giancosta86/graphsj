package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.facets.Weight
import info.gianlucacosta.eighthbridge.fx.controllers.primitive.{EditLink, SingleLink}
import info.gianlucacosta.eighthbridge.fx.vertexnodes.plain.PlainVertexNode
import info.gianlucacosta.eighthbridge.fx.{VertexNode, VisualLink, VisualVertex}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignController, ClassicDesignLink, ClassicDesignVertex}
import info.gianlucacosta.helios.fx.dialogs.{Alerts, InputDialogs}

class CpmDesignController
  extends ClassicDesignController
    with SingleLink {

  private val DialogConfirmed =
    Some

  private val DialogCanceled =
    None

  override protected def createVertex(): ClassicDesignVertex =
    new ClassicDesignVertex

  override protected def createLink(): ClassicDesignLink =
    new CpmDesignArc

  override def createVertexNode(vertex: VisualVertex): VertexNode =
    new PlainVertexNode(graphCanvas, vertex)

  override def editLink(link: VisualLink): Unit = {
    val cpmArc =
      link.asInstanceOf[CpmDesignArc]

    askForActivity(cpmArc.activity)
      .foreach(updatedActivity => {
        val updatedArc =
          cpmArc.setActivity(updatedActivity)

        val duplicatedActivity: Boolean =
          graph.isActivityDuplicated(updatedArc)

        if (duplicatedActivity) {
          Alerts.showWarning("Another activity having the same name already exists!")
        } else {
          graph =
            graph.updateLink(updatedArc)
        }
      })
  }

  private def askForActivity(initialActivity: Option[Activity]): Option[Option[Activity]] = {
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
                DialogConfirmed(
                  Some(
                    Activity(updatedName, updatedDuration)
                  )
                )
              } else
                DialogConfirmed(None)

            case None =>
              DialogCanceled
          }
        } else
          DialogConfirmed(None)

      case None =>
        DialogCanceled
    }
  }

  private def askForName(initialName: String): Option[String] =
    InputDialogs.askForString(
      header =
        EditLink.Header,
      message =
        "Activity name (or empty):",
      initialValue =
        initialName
    )

  private def askForDuration(initialDuration: Weight): Option[Weight] =
    InputDialogs.askForDouble(
      header =
        EditLink.Header,
      message =
        "Activity duration:",
      initialValue =
        initialDuration
    )
}
