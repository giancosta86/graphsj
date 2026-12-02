package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.core.facets.Weight

case class Tag(
              sign: TagSign,
              vertex: FordFulkersonRuntimeVertex,
              delta: Weight
)
