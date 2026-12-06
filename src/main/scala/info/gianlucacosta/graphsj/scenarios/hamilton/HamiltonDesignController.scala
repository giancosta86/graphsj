package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.eighthbridge.fx.controllers.editing.EditVertexName
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignController, ClassicDesignLink, ClassicDesignVertex, ClassicVertexNamingController}

class HamiltonDesignController
  extends ClassicVertexNamingController
  with EditVertexName
  with HamiltonController {
  override protected def createVertex(): ClassicDesignVertex =
    new ClassicDesignVertex

  override protected def createLink(): ClassicDesignLink =
    new ClassicDesignArc
}
