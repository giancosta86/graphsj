package info.gianlucacosta.graphsj.sdk

trait GraphMappingScenario extends Scenario {
  override def createRuntimeGraph(designGraph: TDesignGraph, algorithm: TAlgorithm): TAlgorithm#G =
    designGraph
      .copyWithFacetsTo(
        targetGraph =
          createEmptyRuntimeGraph(designGraph, algorithm),
        targetVertexCreator =
          (designVertex) =>
            createRuntimeVertex(designVertex, algorithm),
        targetLinkCreator =
          (firstAnchor, secondAnchor, designLink) =>
            createRuntimeLink(firstAnchor, secondAnchor, designLink, algorithm)
      )
      .asInstanceOf[TAlgorithm#G]

  protected def createEmptyRuntimeGraph(designGraph: TDesignGraph, algorithm: TAlgorithm): TAlgorithm#G

  protected def createRuntimeVertex(designVertex: TDesignVertex, algorithm: TAlgorithm): TAlgorithm#V

  protected def createRuntimeLink(firstAnchor: TDesignVertex, secondAnchor: TDesignVertex, designLink: TDesignLink, algorithm: TAlgorithm): TAlgorithm#L
}
