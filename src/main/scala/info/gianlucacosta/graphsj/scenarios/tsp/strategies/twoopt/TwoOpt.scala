package info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoopt

import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspRuntimeEdge, TspRuntimeVertex, TspStrategy}
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.{GoOn, Succeed}
import info.gianlucacosta.helios.maths.DoubleUtils._
import info.gianlucacosta.helios.collections.CollectionsSmartFormat._

object TwoOpt {
  val StrategyName: String =
    "Two-Opt tour optimization (2-opt)"
}

class TwoOpt(
              startVertex: TspAlgorithm#V,
              initialTourVertexes: List[TspRuntimeVertex],
              initialTourEdges: Set[TspRuntimeEdge]
            ) extends TspStrategy(startVertex) {
  private var _tourVertexes: List[V] =
    initialTourVertexes

  private var _tourEdges: Set[L] =
    initialTourEdges

  private var improved: Boolean =
    false

  def this(startVertex: TspAlgorithm#V) = {
    this(
      startVertex =
        startVertex,
      initialTourVertexes =
        Nil,
      initialTourEdges =
        Set()
    )
  }

  override def handleInit(graph: G, console: OutputConsole): TspAlgorithm#Outcome = {
    if (_tourVertexes.isEmpty) {
      require(_tourEdges.isEmpty)

      _tourVertexes =
        graph
          .vertexes
          .toList
          .sortBy(_.name)

      _tourVertexes :+=
        _tourVertexes.head

      _tourEdges =
        _tourVertexes
          .sliding(2)
          .map(window => {
            val one: V =
              window.head

            val another: V =
              window.last

            val windowLink =
              graph.getLinksBetween(one, another)
                .headOption

            require(
              windowLink.nonEmpty,
              s"Cannot run the standalone strategy on this graph: there is no link between '${one.name}' and '${another.name}'!"
            )

            windowLink.get
          })
          .toSet

    }

    require(
      _tourVertexes.size == graph.vertexes.size + 1
    )

    require(
      _tourEdges.size == graph.vertexes.size
    )

    GoOn()
  }

  override def handleMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome = {
    improved =
      false

    Range(0, _tourVertexes.size - 3).foreach(i => {
      val j =
        i + 1

      Range(i + 2, _tourVertexes.size - 1).foreach(k => {
        val l =
          k + 1

        val vi =
          _tourVertexes(i)

        val vj =
          _tourVertexes(j)

        val vk =
          _tourVertexes(k)

        val vl =
          _tourVertexes(l)

        val ij =
          graph
            .getMinLinkBetween(vi, vj)
            .get

        val kl =
          graph
            .getMinLinkBetween(vk, vl)
            .get

        val currentEdges =
          Set(ij, kl)

        graph.getMinLinkBetween(vi, vk).foreach(ik =>
          graph.getMinLinkBetween(vj, vl).foreach(jl => {
            val potentialEdges =
              Set(ik, jl)

            val weightLoss =
              currentEdges.totalWeight - potentialEdges.totalWeight

            if (weightLoss > 0) {
              _tourEdges =
                _tourEdges -- currentEdges ++ potentialEdges

              val subtourVertexesToReverse =
                _tourVertexes.slice(j, l)

              _tourVertexes =
                _tourVertexes.take(j) ++
                  subtourVertexesToReverse.reverse ++
                  _tourVertexes.drop(l)

              console.writeln()
              console.writeln(s"Replaced tour edges ${currentEdges.toAnchorStrings(graph).toSmartString} with ${potentialEdges.toAnchorStrings(graph).toSmartString}. Weight loss: ${weightLoss.toSmartString}")
              console.writeln()

              improved =
                true
            }
          })
        )
      })
    })

    if (improved)
      GoOn()
    else
      Succeed()
  }

  override def tourVertexes: List[V] =
    _tourVertexes

  override def tourEdges: Set[L] =
    _tourEdges
}
