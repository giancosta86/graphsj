package info.gianlucacosta.graphsj.sdk.classic.runtime

import info.gianlucacosta.eighthbridge.core.directed.HasDefaultBarbs
import info.gianlucacosta.eighthbridge.fx.VisualArc
import info.gianlucacosta.graphsj.sdk.classic.ClassicAlgorithm

class ClassicRuntimeArc(algorithm: ClassicAlgorithm)
  extends ClassicRuntimeLink(algorithm)
    with VisualArc
    with HasDefaultBarbs
