package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.HasLabel
import info.gianlucacosta.eighthbridge.fx.facets.HasOptionalCustomLabelCenterSettable
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignArc, ClassicDesignLink}

class CpmDesignArc
  extends ClassicDesignArc
    with HasOptionalActivitySettable
    with HasLabel
    with HasOptionalCustomLabelCenterSettable {
  override def label: String =
    super[HasOptionalActivitySettable].toString
}
