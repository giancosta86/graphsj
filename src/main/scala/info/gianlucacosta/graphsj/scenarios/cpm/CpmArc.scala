package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.facets.{HasLabel, HasStyleClasses}
import info.gianlucacosta.eighthbridge.fx.VisualArc
import info.gianlucacosta.eighthbridge.fx.facets.HasOptionalCustomLabelCenterSettable

trait CpmArc
  extends VisualArc
  with HasLabel
  with HasOptionalCustomLabelCenterSettable
  with HasStyleClasses
  with HasOptionalActivitySettable
{
  override def styleClasses: Set[String] =
    if (activity.isEmpty)
      Set("transitional")
    else
      Set()

  override def label: String =
    super[HasOptionalActivitySettable].toString
}
