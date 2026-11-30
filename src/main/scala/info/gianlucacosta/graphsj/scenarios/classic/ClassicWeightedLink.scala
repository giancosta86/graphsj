package info.gianlucacosta.graphsj.scenarios.classic

import info.gianlucacosta.eighthbridge.core.facets.{HasLabel, HasWeightBoundedSettable}
import info.gianlucacosta.eighthbridge.fx.VisualLink
import info.gianlucacosta.eighthbridge.fx.facets.HasOptionalCustomLabelCenterSettable

trait ClassicWeightedLink
    extends VisualLink
    with HasWeightBoundedSettable
    with HasLabel
    with HasOptionalCustomLabelCenterSettable {
  override def label: String =
    super[HasWeightBoundedSettable].toString
}
