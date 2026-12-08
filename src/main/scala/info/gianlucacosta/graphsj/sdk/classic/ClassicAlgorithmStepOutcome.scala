package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.eighthbridge.core.Graph
import info.gianlucacosta.eighthbridge.fx.VisualGraph
import info.gianlucacosta.graphsj.sdk.classic.runtime.{ClassicRuntimeLink, ClassicRuntimeVertex}


object ClassicAlgorithmStepOutcome {
  //TODO! Use this as much as possible!
  implicit class OptionExtensions[
    T
  ](
                                      self: Option[T]
  ) {
    def mapToOutcome[
      V <: ClassicRuntimeVertex,
      L <: ClassicRuntimeLink
    ](mapper: (T) => ClassicAlgorithmStepOutcome[V, L]): ClassicAlgorithmStepOutcome[V, L] = {
      self
        .map(mapper)
        .getOrElse(Cancel())
    }
  }
}

sealed trait ClassicAlgorithmStepOutcome[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink] {
  val graph: Option[Graph[V, L]]

  val canProceed: Boolean

  val solutionReached: Boolean

  def hasNextStep: Boolean =
    canProceed && !solutionReached

  def withGraph(graph: Graph[V, L]): ClassicAlgorithmStepOutcome[V, L]
}

object GoOn {
  def apply[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](): GoOn[V, L] =
    GoOn(None)

  def apply[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](graph: Graph[V, L]): GoOn[V, L] =
    GoOn(Some(graph))
}

case class GoOn[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink] private (
   graph: Option[Graph[V, L]]
) extends ClassicAlgorithmStepOutcome[V, L] {
  override val canProceed: Boolean =
    true

  override val solutionReached: Boolean =
    false

  override def withGraph(graph: Graph[V, L]): ClassicAlgorithmStepOutcome[V, L] =
    GoOn(graph)
}

object Fail {
  def apply[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](): Fail[V, L] =
    Fail(None)

  def apply[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](graph: Graph[V, L]): Fail[V, L] =
    Fail(Some(graph))
}

case class Fail[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink] private (
                                                                              graph: Option[Graph[V, L]]
                                                                            ) extends ClassicAlgorithmStepOutcome[V, L] {
  override val canProceed: Boolean =
    false

  override val solutionReached: Boolean =
    false

  override def withGraph(graph: Graph[V, L]): ClassicAlgorithmStepOutcome[V, L] =
    Fail(graph)
}

object Succeed {
  def apply[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](): Succeed[V, L] =
    Succeed(None)

  def apply[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](graph: Graph[V, L]): Succeed[V, L] =
    Succeed(Some(graph))
}

case class Succeed[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink] private(
  graph: Option[Graph[V, L]]
) extends ClassicAlgorithmStepOutcome[V, L] {
  override val canProceed: Boolean =
    true

  override val solutionReached: Boolean =
    true

  override def withGraph(graph: Graph[V, L]): ClassicAlgorithmStepOutcome[V, L] =
    Succeed(graph)
}

object Cancel {
  def apply[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](): Cancel[V, L] =
    Cancel(None)

  def apply[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink](graph: Graph[V, L]): Cancel[V, L] =
    Cancel(Some(graph))
}

case class Cancel[V <: ClassicRuntimeVertex, L <: ClassicRuntimeLink] private (
  graph: Option[Graph[V, L]] =
    None
) extends ClassicAlgorithmStepOutcome[V, L] {
  override val canProceed: Boolean =
    false

  override val solutionReached: Boolean =
    false

  override def withGraph(graph: Graph[V, L]): ClassicAlgorithmStepOutcome[V, L] =
    Cancel(graph)
}