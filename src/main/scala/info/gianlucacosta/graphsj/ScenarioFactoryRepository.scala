package info.gianlucacosta.graphsj

import info.gianlucacosta.graphsj.sdk.ScenarioFactory
import info.gianlucacosta.helios.services.ServiceDirectory

import java.nio.file.{Files, Path}
import java.time.Duration

class ScenarioFactoryRepository(directory: Path) {
  private val scenarioDirectory =
    new ServiceDirectory(
      directory =
        directory,
      pollInterval =
        Duration.ofMillis(4500)
    )

  def classLoader: ClassLoader =
    scenarioDirectory.classLoader

  def scenarioFactories: Set[ScenarioFactory] =
    scenarioDirectory.servicesOfType[ScenarioFactory]
}
