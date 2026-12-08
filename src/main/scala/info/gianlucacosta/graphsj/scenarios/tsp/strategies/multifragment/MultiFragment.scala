package info.gianlucacosta.graphsj.scenarios.tsp.strategies.multifragment

import info.gianlucacosta.eighthbridge.core.undirected.UnionFind
import info.gianlucacosta.graphsj.scenarios.tsp.{TspAlgorithm, TspStrategy}
import info.gianlucacosta.graphsj.sdk.OutputConsole
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, Conclude, GoOn}

object MultiFragment {
  val StrategyName =
    "Multi-fragment (MF)"
}

class MultiFragment extends TspStrategy {
  private type Fragment =
    Set[V]

  private var _tourVertexes: List[V] =
    Nil

  private var fragmentByVertex: Map[V, Fragment] =
    Map()

  private var unionFind: UnionFind[V, L] =
    _

  private var sortedEdges: List[L] =
    Nil

  private var currentEdgeIndex: Int =
    0

  override def onInit(graph: G, console: OutputConsole, startVertex: V): TspAlgorithm#Outcome = {
    _tourVertexes =
      List(startVertex)

    fragmentByVertex =
      graph
        .vertexes
        .map(_ -> Set[V]())
        .toMap

    unionFind =
      new UnionFind(graph)

    sortedEdges =
      graph
        .links
        .toList
        .sortBy(link => {
            val sortedNameAnchors =
              graph
                .getAnchorPair(link)
                .get
                .sortedNamePair

            (link.weight, sortedNameAnchors)
          })

    GoOn()
  }

  override def onMainStep(stepIndex: Int, graph: G, console: OutputConsole): TspAlgorithm#Outcome = {
    while (currentEdgeIndex < sortedEdges.size) {
      val currentEdge =
        sortedEdges(currentEdgeIndex)

      currentEdgeIndex +=
        1

      val (vi, vj) =
        graph
          .getAnchorPair(currentEdge)
          .get

      val iFragment =
        fragmentByVertex(vi)

      if (iFragment.size < 2 && !iFragment.contains(vj)) {
        val jFragment =
          fragmentByVertex(vj)

        if (jFragment.size < 2) {
          val nextUnionFind =
            unionFind.add(currentEdge)

          if (nextUnionFind.hasCycles) {
            if (nextUnionFind.edges.size == graph.vertexes.size) {
              unionFind =
                nextUnionFind

              fragmentByVertex +=
                vi -> (iFragment + vj)

              fragmentByVertex +=
                vj -> (jFragment + vi)

              return Conclude()
            }
          } else {
            unionFind =
              nextUnionFind

            fragmentByVertex +=
              vi -> (iFragment + vj)

            fragmentByVertex +=
              vj -> (jFragment + vi)

            return GoOn()
          }
        }
      }
    }

    console.writeln()
    //TODO! Introduce a "fail" outcome, too! And print "** NOT SOLUTION COULD BE FOUND **" automatically for it!
    console.writeln("*** NO SOLUTION COULD BE FOUND ***")
    Cancel()
  }


  override def onConclusion(stepIndex: Int, graph: G, console: OutputConsole): Unit = {
    computeTourVertexes()
  }

  private def computeTourVertexes(): Unit = {
    val startVertex =
      _tourVertexes
        .head

    var reversedTourVertexes =
      List(startVertex)

    var fringeByVertex: Map[V, Set[V]] =
      fragmentByVertex

    val secondVertex =
      fringeByVertex(startVertex)
        .toList
        .minBy(_.name)

    fringeByVertex +=
      startVertex -> Set()

    fringeByVertex +=
      secondVertex ->
        (fringeByVertex(secondVertex) - startVertex)

    var currentVertex =
      secondVertex

    while (currentVertex != startVertex) {
      reversedTourVertexes =
        currentVertex :: reversedTourVertexes

      fringeByVertex =
        fringeByVertex
          .map { //TODO! Check the uses of .mapValues() all over the codebase!
            case (vertex, fringe) =>
              vertex -> (fringe - currentVertex)
          }

      val nextVertex =
        fringeByVertex(currentVertex)
          .head

      currentVertex =
        nextVertex
    }

    reversedTourVertexes =
      startVertex :: reversedTourVertexes

    _tourVertexes =
      reversedTourVertexes
        .reverse
  }

  override def tourVertexes: List[V] =
    _tourVertexes

  override def tourEdges: Set[L] =
    unionFind.edges
}
