package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.eighthbridge.facets.Weight
import info.gianlucacosta.graphsj.sdk.classic.design.ClassicDesignVertex
import info.gianlucacosta.graphsj.sdk.classic.{ClassicAlgorithm, ClassicDirectedAlgorithm, GoOn, Succeed}
import info.gianlucacosta.helios.maths.DoubleUtils._

class CpmAlgorithm(verbose: Boolean)
  extends ClassicDirectedAlgorithm(verbose)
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

  private var reversedSortedVertexes: List[V] =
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

  override protected def handleInit(): Outcome = {
    val (indexedGraph, reversedSortedVertexes) =
      graph.fold(
        (graph, List[V]())
      ) {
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
        .getOrElse(
          throw new Exception("Cannot index the vertexes: there are cycles in the graph!")
        )

    sortedVertexes =
      reversedSortedVertexes.reverse

    this.reversedSortedVertexes =
      reversedSortedVertexes

    GoOn(indexedGraph)
  }

  override protected def handleMainStep(): Outcome =
    stepIndex match {
      case 1 =>
        computeMinTimes()

        printStepEnd()

        printVertexLabels()

        GoOn()

      case 2 =>
        computeMaxTimes()

        printStepEnd()

        printVertexLabels()

        Succeed()
    }

  private def computeMinTimes(): Unit = {
    _minTimeByVertex =
      sortedVertexes
        .drop(1)
        .foldLeft(
          Map[V, Weight](
            sortedVertexes.head ->
              0
          )
        )((cumulatedMap, currentVertex) => {
          val tMin: Weight =
            graph
              .getPredecessors(currentVertex)
              .map(predecessor =>
                cumulatedMap(predecessor) +
                  graph.getMinWeightBetween(predecessor, currentVertex)
              )
              .max

          cumulatedMap +
            (currentVertex -> tMin)
        })
  }

  private def computeMaxTimes(): Unit = {
    val lastVertex =
      reversedSortedVertexes.head

    _maxTimeByVertex =
      reversedSortedVertexes
        .drop(1)
        .foldLeft(
          Map(
            lastVertex ->
              _minTimeByVertex(lastVertex)
          )
        )((cumulatedMap, currentVertex) => {
          val tMax: Weight =
            graph
              .getSuccessors(currentVertex)
              .map(successor =>
                cumulatedMap(successor) -
                  graph.getMinWeightBetween(currentVertex, successor)
              )
              .min

          cumulatedMap +
            (currentVertex -> tMax)
        })
  }

  override protected def onSuccess(): Unit = {
    super.onSuccess()

    activityLinks
      .foreach(activityLink => {
        val (source, target) =
          graph
            .getAnchorPair(activityLink)
            .get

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

    console.writeHeader("Activity Table")

    val sortedActivitiesAndStats =
      activityLinks
        .toList
        .map(link =>
          link.activity.get ->
            activityStatsByLink(link)
        )
        .sortBy(_._1.name)

    sortedActivitiesAndStats.foreach {
      case (activity, stats) =>
        val lineBuilder =
          new StringBuilder

        lineBuilder.append("* ")

        lineBuilder.append(activity)

        lineBuilder.append(" --> ")

        lineBuilder.append("EST=")
        lineBuilder.append(stats.earlyStartTime.toSmartString)

        lineBuilder.append(" ")

        lineBuilder.append("LST=")
        lineBuilder.append(stats.lateStartTime.toSmartString)

        lineBuilder.append(" ")

        lineBuilder.append("S=")
        lineBuilder.append(stats.float.toSmartString)

        if (stats.isCritical) {
          lineBuilder.append(" CRITICAL")
        }

        console.writeln(lineBuilder.toString)
    }

    console.writeln()

    val criticalActivityNames: List[String] =
      sortedActivitiesAndStats
        .collect {
          case (activity, stats) if stats.isCritical =>
            activity.name
        }

    console.writeln("Critical activities", criticalActivityNames)
  }

  override def hasInSolution(link: L): Boolean =
    getActivityStats(link)
      .exists(_.isCritical)
}
