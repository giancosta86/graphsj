package info.gianlucacosta.graphsj

import info.gianlucacosta.graphsj.scenarios.cpm.CpmScenarioFactory
import info.gianlucacosta.graphsj.scenarios.fordfulkerson.FordFulkersonScenarioFactory
import info.gianlucacosta.graphsj.scenarios.hamilton.HamiltonScenarioFactory
import info.gianlucacosta.graphsj.scenarios.prim.PrimScenarioFactory
import info.gianlucacosta.graphsj.scenarios.spp.SppScenarioFactory
import info.gianlucacosta.graphsj.scenarios.tsp.TspScenarioFactory
import info.gianlucacosta.graphsj.sdk.{Scenario, ScenarioFactory}
import info.gianlucacosta.helios.files.DirectoryWatcher
import info.gianlucacosta.helios.services.ServiceDirectory
import org.reflections.Reflections
import org.reflections.util.ConfigurationBuilder

import java.io.File
import java.lang.reflect.Modifier
import java.net.URLClassLoader
import java.nio.file.{Files, Path}
import java.time.Duration
import scala.collection.JavaConversions._

class ScenarioFactoryRepository(directory: Path) {
  private val scenarioDirectory =
    new ServiceDirectory[ScenarioFactory](
      serviceRootClass =
        classOf[ScenarioFactory],
      directory =
        directory,
      pollInterval =
        Duration.ofMillis(4500)
    )

  def classLoader: ClassLoader =
    scenarioDirectory.classLoader

  def scenarioFactories: Seq[ScenarioFactory] =
    internalScenarioFactories ++ scenarioDirectory.services


  //TODO! Del this?
  private val internalScenarioFactories: List[ScenarioFactory] =
    List(
      new PrimScenarioFactory,
      new SppScenarioFactory,
      new FordFulkersonScenarioFactory,
      new CpmScenarioFactory,
      new HamiltonScenarioFactory,
      new TspScenarioFactory
    )
}
