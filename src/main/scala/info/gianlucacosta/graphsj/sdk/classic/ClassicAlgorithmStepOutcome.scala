package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.eighthbridge.core.Graph
import info.gianlucacosta.eighthbridge.fx.VisualGraph
import info.gianlucacosta.graphsj.sdk.classic.runtime.{ClassicRuntimeLink, ClassicRuntimeVertex}

sealed trait ClassicAlgorithmStepOutcome[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink] {
  val graph: Option[Graph[V, L]]

  val canProceed: Boolean

  val conclusionReached: Boolean

  def hasNextStep: Boolean =
    canProceed && !conclusionReached
}

case class GoOn[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](
   graph: Option[Graph[V, L]] =
      None
) extends ClassicAlgorithmStepOutcome[V, L] {
  override val canProceed: Boolean =
    true

  override val conclusionReached: Boolean =
    false
}

case class Conclude[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](
  graph: Option[Graph[V, L]] =
    None
) extends ClassicAlgorithmStepOutcome[V, L] {
  override val canProceed: Boolean =
    true

  override val conclusionReached: Boolean =
    true
}

case class Cancel[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](
  graph: Option[Graph[V, L]] =
    None
) extends ClassicAlgorithmStepOutcome[V, L] {
  override val canProceed: Boolean =
    false

  override val conclusionReached: Boolean =
    false
}