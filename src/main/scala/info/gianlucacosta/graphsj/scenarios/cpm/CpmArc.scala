package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.HasLabel
import info.gianlucacosta.eighthbridge.fx.VisualArc
import info.gianlucacosta.eighthbridge.fx.facets.HasOptionalCustomLabelCenterSettable

trait CpmArc
  extends VisualArc
  with HasOptionalActivitySettable
  with HasLabel
  with HasOptionalCustomLabelCenterSettable
{
  override def label: String =
    super[HasOptionalActivitySettable].toString
}
