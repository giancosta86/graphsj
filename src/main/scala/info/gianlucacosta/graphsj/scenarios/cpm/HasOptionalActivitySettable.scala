package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.{Prototype, TimestampedPrototype}

trait HasOptionalActivitySettable extends TimestampedPrototype with HasOptionalActivity {
  private var _activity: Option[Activity] =
    None

  override def activity: Option[Activity] =
    _activity

  def setActivity(activity: Option[Activity]): this.type = {
    if (activity != _activity) {
      val result =
        clone()

      result._activity =
        activity

      result
    } else
      this
  }

  override def toString: String =
    _activity
      .map(_.toString)
      .getOrElse("")
}
