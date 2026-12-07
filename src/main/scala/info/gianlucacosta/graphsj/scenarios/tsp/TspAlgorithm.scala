package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.sdk.classic.{Cancel, ClassicAlgorithm, ClassicWeightedLink, GoOn}
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignEdge, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeEdge

class TspAlgorithm(verbose: Boolean) extends ClassicAlgorithm(verbose) {
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    ClassicDesignEdge with ClassicWeightedLink

  override type V =
    TspRuntimeVertex

  override type L =
    ClassicRuntimeEdge with ClassicWeightedLink

  private var treeVertexes: Set[V] =
    Set()

  private var treeEdges: Set[L] =
    Set()

  def treeWeight: Weight =
    treeEdges.totalWeight

  private var fringe: List[V] =
    Nil

  private var _closestTreeVertexByVertex: Map[V, V] =
    Map()

  def closestTreeVertexByVertex: Map[V, V] =
    _closestTreeVertexByVertex

  private var _minDistanceFromTreeByVertex: Map[V, Weight] =
    Map()

  def minDistanceFromTreeByVertex: Map[V, Weight] =
    _minDistanceFromTreeByVertex

  private var nextTreeVertex: V = _

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new TspRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new ClassicRuntimeEdge(this) with ClassicWeightedLink

  override protected def onInit(): Outcome = {
    GoOn[V, L]()
  }

  override protected def onMainStep(): Outcome = {
    Cancel[V, L]()
  }

  override def hasInPartialSolution(vertex: V): Boolean =
    false

  override def hasInPartialSolution(link: L): Boolean =
    treeEdges.contains(link)

  override def hasInConclusion(link: L): Boolean = super.hasInConclusion(link)
}
