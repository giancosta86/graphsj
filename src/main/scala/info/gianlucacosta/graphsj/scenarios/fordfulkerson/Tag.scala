package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.eighthbridge.core.facets.Weight

sealed trait Tag

case class Plus(
                 vertex: FordFulkersonRuntimeVertex,
                 delta: Weight
               ) extends Tag

case class Minus(
                  vertex: FordFulkersonRuntimeVertex,
                  delta: Weight
                ) extends Tag