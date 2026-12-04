package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.eighthbridge.core.facets.{HasBoundedWeightSettable, HasLabel}
import info.gianlucacosta.eighthbridge.fx.VisualLink
import info.gianlucacosta.eighthbridge.fx.facets.HasOptionalCustomLabelCenterSettable

trait ClassicWeightedLink
    extends VisualLink
    with HasBoundedWeightSettable
    with HasLabel
    with HasOptionalCustomLabelCenterSettable {
  override def label: String =
    super[HasBoundedWeightSettable].toString
}
