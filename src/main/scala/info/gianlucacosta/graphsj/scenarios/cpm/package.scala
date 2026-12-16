package info.gianlucacosta.graphsj.scenarios

import info.gianlucacosta.eighthbridge.fx.VisualGraph

package object cpm {
  implicit class CpmGraphExtensions(self: VisualGraph) {
    def isActivityDuplicated(arc: CpmArc): Boolean = {
      arc.activity.exists(activity =>
        (self.links - arc)
          .exists(
            _.asInstanceOf[CpmArc]
              .activity
              .map(_.name)
              .getOrElse("") == activity.name
          )
      )
    }
  }
}
