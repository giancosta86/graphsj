package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.fx.controllers.editing.{EditLinkWeightAndCapacity, EditVertexName}
import info.gianlucacosta.graphsj.sdk.classic.ClassicWeightedLink
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignLink, ClassicDesignVertex, ClassicVertexNamingController}

class FordFulkersonDesignController
  extends ClassicVertexNamingController
    with EditVertexName
    with EditLinkWeightAndCapacity {

  override protected val enforceLimitedCapacity: Boolean =
    false

  override protected def createVertex(): ClassicDesignVertex =
    new ClassicDesignVertex

  override protected def createLink(): ClassicDesignLink =
    new ClassicDesignArc
      with ClassicWeightedLink
}
