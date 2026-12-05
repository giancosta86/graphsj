package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.core.facets.Weight
import info.gianlucacosta.graphsj.sdk.classic.{ClassicAlgorithm, Conclude, GoOn}
import info.gianlucacosta.graphsj.sdk.classic.design.ClassicDesignVertex
import info.gianlucacosta.helios.mathutils.Numbers

class CpmAlgorithm(verbose: Boolean)
  extends ClassicAlgorithm(verbose)
{
  override type DesignV =
    ClassicDesignVertex

  override type DesignL =
    CpmDesignArc

  override type V =
    CpmRuntimeVertex

  override type L =
    CpmRuntimeArc

  private var sortedVertexes: List[V] =
    Nil

  private var _minTimeByVertex: Map[V, Weight] =
    Map()

  def getMinTime(vertex: V): Option[Weight] =
    _minTimeByVertex.get(vertex)

  private var _maxTimeByVertex: Map[V, Weight] =
    Map()

  def getMaxTime(vertex: V): Option[Weight] =
    _maxTimeByVertex.get(vertex)

  private def activityLinks: Set[L] =
    graph
      .links
      .filter(_.activity.nonEmpty)

  private var activityStatsByLink: Map[L, ActivityStats] =
    Map()

  def getActivityStats(link: L): Option[ActivityStats] =
    activityStatsByLink.get(link)

  override protected def createRuntimeVertex(designVertex: DesignV): V =
    new CpmRuntimeVertex(this)

  override protected def createRuntimeLink(firstAnchor: DesignV, secondAnchor: DesignV, designLink: DesignL): L =
    new CpmRuntimeArc(this)

  override protected def checkRequirements(): Unit = {
    super.checkRequirements()

    require(
      graph.rootVertexes.size == 1,
      "There must be exactly one root vertex in the graph!"
    )

    require(
      graph.leafVertexes.size == 1,
      "There must be exactly one leaf vertex in the graph!"
    )
  }

  override protected def onInit(): Outcome = {
    val (indexedGraph, reversedSortedVertexes) =
      graph.fold((graph, List[V]())) {
        case ((cumulatedGraph, cumulatedReversedVertexes), vertex) =>
          val currentIndex =
            cumulatedReversedVertexes.size

          val updatedVertex =
            vertex.setName(currentIndex.toString)

          val updatedGraph =
            cumulatedGraph
              .updateVertex(updatedVertex)

          (
            updatedGraph,
            updatedVertex::cumulatedReversedVertexes
          )
      }
        .get

    sortedVertexes =
      reversedSortedVertexes.reverse

    GoOn(indexedGraph)
  }

  override protected def onMainStep(): Outcome =
    stepIndex match {
      case 1 =>
        computeMinTimes()
        GoOn()

      case 2 =>
        computeMaxTimes()
        Conclude()
    }

  private def computeMinTimes(): Unit = {
    _minTimeByVertex =
      Map(sortedVertexes.head -> 0)

    sortedVertexes
      .drop(1)
      .foreach(currentVertex => {
        val tMin: Weight =
          graph
            .getPredecessors(currentVertex)
            .map(predecessor =>
              _minTimeByVertex(predecessor) +
                graph.getMinWeightBetween(predecessor, currentVertex)
            )
            .max

        _minTimeByVertex +=
          currentVertex -> tMin
      })
  }

  private def computeMaxTimes(): Unit = {
    val lastVertex =
      sortedVertexes.last

    _maxTimeByVertex =
      Map(
        lastVertex ->
          _minTimeByVertex(lastVertex)
      )

    sortedVertexes
      .reverse
      .drop(1)
      .foreach(currentVertex => {
        val tMax: Weight =
          graph
            .getSuccessors(currentVertex)
            .map(successor =>
              _maxTimeByVertex(successor) -
                graph.getMinWeightBetween(currentVertex, successor)
            )
            .min

        _maxTimeByVertex +=
          currentVertex -> tMax
      })
  }

  override def hasInConclusion(link: L): Boolean =
    getActivityStats(link)
      .exists(_.isCritical)

  override protected def onConclusion(): Unit = {
    activityLinks
      .foreach(activityLink => {
        val (source, target) =
          graph.getAnchorPair(activityLink).get

        val activityStats =
          ActivityStats(
            earlyStartTime =
              _minTimeByVertex(source),
            lateStartTime =
              _maxTimeByVertex(target) - activityLink.weight
          )

        activityStatsByLink +=
          activityLink -> activityStats
      })
  }

  override protected def printConclusion(): Unit = {
    console.writeHeader("Activity Table")
    console.writeln()

    val activitiesAndStats =
      activityLinks
        .toList
        .map(link =>
          link.activity.get -> activityStatsByLink(link)
        )
        .sortBy(_._1.name)

    activitiesAndStats.foreach {
      case (activity, stats) =>
        val lineBuilder =
          new StringBuilder

        lineBuilder.append(activity)

        lineBuilder.append(" --> ")

        lineBuilder.append("EST=")
        lineBuilder.append(Numbers.smartString(stats.earlyStartTime))

        lineBuilder.append(" ")

        lineBuilder.append("LST=")
        lineBuilder.append(Numbers.smartString(stats.lateStartTime))

        lineBuilder.append(" ")

        lineBuilder.append("S=")
        lineBuilder.append(Numbers.smartString(stats.float))

        lineBuilder.append(" ")

        lineBuilder.append("CRIT?")
        lineBuilder.append(
          if (stats.isCritical)
            "Y"
          else
            "N"
        )

        console.writeln(lineBuilder.toString)
    }

    console.writeln()

    val criticalActivityNames: List[String] =
      activitiesAndStats
        .collect {
          case (activity, stats) if stats.isCritical =>
            activity.name
        }

    console.writeln("Critical activities", criticalActivityNames)
  }
}
