package info.gianlucacosta.graphsj

import info.gianlucacosta.graphsj.scenarios.cpm.CpmScenarioFactory
import info.gianlucacosta.graphsj.scenarios.fordfulkerson.FordFulkersonScenarioFactory
import info.gianlucacosta.graphsj.scenarios.hamilton.HamiltonScenarioFactory
import info.gianlucacosta.graphsj.scenarios.prim.PrimScenarioFactory
import info.gianlucacosta.graphsj.scenarios.spp.SppScenarioFactory
import info.gianlucacosta.graphsj.scenarios.tsp.TspScenarioFactory
import info.gianlucacosta.graphsj.sdk.ScenarioFactory

import java.io.File
import java.nio.file.{Files, Path}
import scala.collection.JavaConversions._

object ScenarioRepository {
  private val PollInterval =
    4000

  def getJarFiles(baseDirectory: Path): Option[List[Path]] =
    try {
      Some(
        Files
          .list(baseDirectory)
          .iterator()
          .toList
          .filter(_.endsWith(".jar"))
      )
    } catch {
      case _: Exception =>
        None
    }
}

class ScenarioRepository(baseDirectory: Path) {
  private var jarsInDirectory: List[Path] =
    ScenarioRepository
      .getJarFiles(baseDirectory)
      .getOrElse(Nil)

  new Thread {
    setDaemon(true)

    start()

    override def run(): Unit = {
      while (true) {
        ScenarioRepository
          .getJarFiles(baseDirectory)
          .foreach(currentJarsInDirectory => {
            if (currentJarsInDirectory != jarsInDirectory) {
              jarsInDirectory =
                currentJarsInDirectory

              reloadJars()
            }
          })

        Thread.sleep(
          ScenarioRepository.PollInterval
        )
      }
    }

    private def reloadJars(): Unit = {

    }
  }

  //TODO!
  /*private val jarFiles: List[File] =
    if (baseDirectory.isDirectory)
      baseDirectory
        .listFiles()
        .filter(
          _.getName.toLowerCase.endsWith(".jar")
        )
        .toList
    else
      Nil

  val scenariosClassLoader = new URLClassLoader(
    jarFiles.map(_.toURI.toURL),
    getClass.getClassLoader
  )

  val scenarioFactories: List[ScenarioFactory] =
    jarFiles
      .flatMap(jarFile =>
        try {
          val configuration =
            new ConfigurationBuilder()
              .addClassLoader(scenariosClassLoader)
              .setUrls(jarFile.toURI.toURL)

          val reflections =
            new Reflections(configuration)

          reflections
            .getSubTypesOf(classOf[ScenarioFactory])
            .filter(scenarioFactoryClass =>
              !Modifier.isAbstract(scenarioFactoryClass.getModifiers) &&
                !scenarioFactoryClass.isInterface
            )
            .map(scenarioFactoryClass =>
              scenarioFactoryClass.newInstance()
            )
        } catch {
          case ex: Exception =>
            ex.printStackTrace(System.err)
            List()
        }
      )
      .sortBy(_.scenarioName)
   */

  val scenariosClassLoader: ClassLoader =
    getClass.getClassLoader

  val scenarioFactories: List[ScenarioFactory] =
    List(
      new PrimScenarioFactory,
      new SppScenarioFactory,
      new FordFulkersonScenarioFactory,
      new CpmScenarioFactory,
      new HamiltonScenarioFactory,
      new TspScenarioFactory
    )
}
