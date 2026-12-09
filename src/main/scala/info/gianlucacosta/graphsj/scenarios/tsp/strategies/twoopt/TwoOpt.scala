package info.gianlucacosta.graphsj.scenarios.tsp.strategies.twoopt

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspRuntimeEdge, TspRuntimeVertex, TspStrategy}
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.{GoOn, Succeed}

object TwoOpt {
  val StrategyName: String =
    "Two-Opt tour optimization (2-opt)"
}

class TwoOpt(
              initialTourVertexes: List[TspRuntimeVertex],
              initialTourEdges: Set[TspRuntimeEdge]
            ) extends TspStrategy {
  private var _tourVertexes: List[V] =
    initialTourVertexes

  private var _tourEdges: Set[L] =
    initialTourEdges

  private var improved: Boolean =
    false

  def this() = {
    this(
      initialTourVertexes =
        Nil,
      initialTourEdges =
        Set()
    )
  }

  override def onInit(graph: G, console: OutputConsole, startVertex: V): TspAlgorithm#Outcome = {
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

  override def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome = {
    improved =
      false

    Range(0, _tourVertexes.size - 3)
      .foreach(i => {
        println(s"@@@@@@@@@@@@@@@ i = ${i}")

        val j =
          i + 1

        println(s"@@@@@@@@@@@@@@@ j = ${j}")

        Range(j + 1, _tourVertexes.size - 1)
          .foreach(k => {
            println(s"@@@@@@@@@@@@@@@ k = ${k}")

            val l =
              k + 1

            println(s"@@@@@@@@@@@@@@@ l = ${l}")

            val vi =
              _tourVertexes(i)

            val vj =
              _tourVertexes(j)

            val vk =
              _tourVertexes(k)

            val vl =
              _tourVertexes(l)


            graph.getMinLinkBetween(vi, vj).foreach(ij =>
              graph.getMinLinkBetween(vk, vl).foreach(kl =>
                graph.getMinLinkBetween(vi, vl).foreach(il =>
                  graph.getMinLinkBetween(vj, vk).foreach(jk => {
                    if (
                      _tourEdges.contains(ij) &&
                        _tourEdges.contains(kl) &&
                        !_tourEdges.contains(il) &&
                        !_tourEdges.contains(jk)
                    ) {
                      val weightToRemove =
                        ij.weight + kl.weight

                      val replacingWeight =
                        il.weight + jk.weight

                      if (weightToRemove > replacingWeight) {
                        val initialTourLength = {
                          _tourEdges //TODO! factorize this as .getTotalWeight!
                            .toList
                            .map(_.weight)
                            .sum
                        }
                        val tourSegmentsToReverse =
                          _tourVertexes.slice(
                            j,
                            j + k - i
                          )

                        _tourVertexes =
                          _tourVertexes.take(j) ++
                            tourSegmentsToReverse.reverse ++
                            _tourVertexes.drop(l)

                        _tourEdges =
                          _tourEdges - ij - kl + il + jk

                        console.writeln()

                        console.writeln(
                          "Removed tour edges",
                          Set(ij, kl)
                            .toAnchorStrings(graph)
                        )

                        console.writeln()

                        console.writeln(
                          "Added tour edges",
                          Set(il, jk)
                            .toAnchorStrings(graph)
                        )

                        val improvedTourLength =
                          _tourEdges
                            .toList
                            .map(_.weight)
                            .sum

                        val tourLengthImprovement =
                          initialTourLength - improvedTourLength

                        console.writeln()

                        console.writeln("Tour length improvement", tourLengthImprovement)

                        console.writeln()

                        improved =
                          true
                      }
                    }
                  })
                )
              )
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
