package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.helios.facets.Facet

trait HasOptionalActivity extends Facet {
  def activity: Option[Activity]
}
