package info.gianlucacosta.graphsj.windows.main

import com.thoughtworks.xstream.XStream
import com.thoughtworks.xstream.converters.ConversionException
import com.thoughtworks.xstream.io.xml.StaxDriver
import info.gianlucacosta.eighthbridge.fx.GraphCanvas
import info.gianlucacosta.graphsj.sdk.Scenario
import info.gianlucacosta.graphsj.{App, ScenarioFactoryRepository}
import info.gianlucacosta.helios.desktop.DesktopUtils
import info.gianlucacosta.helios.fx.app.AppInfo
import info.gianlucacosta.helios.fx.dialogs.{Alerts, BusyDialog, InputDialogs}
import info.gianlucacosta.helios.fx.workspace.Workspace
import javafx.stage.Stage
import scalafx.Includes._
import scalafx.application.Platform
import scalafx.beans.property.ObjectProperty
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control.{Alert, ButtonType}
import scalafx.stage.FileChooser

import java.io.{FileInputStream, FileOutputStream, InputStreamReader, OutputStreamWriter}
import java.net.URL
import java.nio.file.{Files, Path}
import java.util.regex.Pattern
import javax.json.{Json, JsonObject}
import scala.collection.JavaConversions._

private object GraphWorkspace {
  private val PredefinedScenariosJarFileNameRegex =
    Pattern.compile(raw"graphsj-scenarios-\d+(?:[\d\.]+)\.jar")

  //TODO! Replace these with a custom canvas!
  val MinCanvasWidth: Double =
    800

  val MinCanvasHeight: Double =
    600
}

private class GraphWorkspace
(
  appInfo: AppInfo,
  stage: Stage,
  initialScenarioFactoryRepository: ScenarioFactoryRepository,
  documentFileChooser: FileChooser
) extends Workspace(stage, documentFileChooser) {
  private val scenarioRepositoryLock =
    new Object

  private var _scenarioFactoryRepository: ScenarioFactoryRepository = _
  private var xstream: XStream = _

  def scenarioRepository: ScenarioFactoryRepository = {
    scenarioRepositoryLock.synchronized {
      _scenarioFactoryRepository
    }
  }

  def scenarioRepository_=(newValue: ScenarioFactoryRepository): Unit = {
    scenarioRepositoryLock.synchronized {
      _scenarioFactoryRepository =
        newValue

      xstream =
        new XStream(new StaxDriver) {
          setClassLoader(newValue.classLoader)
        }
    }
  }

  scenarioRepository =
    initialScenarioFactoryRepository

  val scenario =
    ObjectProperty[Option[Scenario]](None)


  scenario.onInvalidate {
    scenario().foreach(scenario => {
      val stylesheets =
        MainWindowController.AppStylesheet.toExternalForm :: scenario.stylesheets

      stage.scene().getStylesheets.setAll(stylesheets: _*)
    })
  }

  val designCanvas =
    ObjectProperty[Option[GraphCanvas]](None)

  override protected def doNew(): Boolean = {
    if (scenarioRepository.scenarioFactories.isEmpty) {
      val installPredefinedScenariosButton =
        new ButtonType("Install predefined scenarios")

      val showScenariosDirectoryButton =
        new ButtonType("Show scenarios directory")

      val noScenariosAlert = new Alert(AlertType.Confirmation) {
        initOwner(stage)

        headerText =
          "No scenarios installed"

        contentText = (
          s"${appInfo.name} requires at least one scenario.\n\n"
            + s"${appInfo.name} can automatically install the predefined scenario pack; alternatively, "
            + "you can download one or more .jar files providing scenarios and copy them "
            + "to the scenarios directory."
          )

        buttonTypes = List(
          installPredefinedScenariosButton,
          showScenariosDirectoryButton,
          ButtonType.Cancel
        )

        Alerts.fix(this)
      }

      val noScenariosResolutionOption =
        noScenariosAlert.showAndWait()

      noScenariosResolutionOption match {
        case Some(`installPredefinedScenariosButton`) =>
          installPredefinedScenarios()


        case Some(`showScenariosDirectoryButton`) =>
          showScenariosDirectory()

        case _ =>
        //Just do nothing
      }

      return false
    }

    val scenarioFactoryOption =
      InputDialogs.askForItem(
        "Scenario:",
        scenarioRepository
          .scenarioFactories
          .toList
          .sortBy(_.scenarioName),
        header = "New scenario..."
      )

    scenarioFactoryOption.exists(scenarioFactory => {
      val newScenarioOption =
        scenarioFactory.createScenario

      newScenarioOption.exists(newScenario => {
        val newDesignCanvas =
          new GraphCanvas {
            controller() =
              newScenario.createDesignController()

            graph() =
              newScenario.createDesignGraph()

            minWidth =
              GraphWorkspace.MinCanvasWidth

            minHeight =
              GraphWorkspace.MinCanvasHeight
          }

        scenario() =
          Some(newScenario)

        designCanvas() =
          Some(newDesignCanvas)

        true
      })
    })
  }

  override protected def doOpen(sourceFile: Path): Boolean = {
    try {
      val sourceReader =
        new InputStreamReader(
          new FileInputStream(sourceFile.toFile),
          "UTF-8"
        )

      try {
        val loadedObject =
          scenarioRepositoryLock.synchronized {
            xstream.fromXML(sourceReader)
          }

        val document =
          loadedObject.asInstanceOf[GraphDocument]

        scenario() =
          Some(document.scenario)

        designCanvas() =
          Some(
            new GraphCanvas {
              controller() =
                document.scenario.createDesignController()

              graph() =
                document.designGraph

              minWidth =
                GraphWorkspace.MinCanvasWidth

              minHeight =
                GraphWorkspace.MinCanvasHeight
            }
          )
      } finally {
        sourceReader.close()
      }
    } catch {
      case ex: ConversionException =>
        val lastColonIndex =
          ex.getShortMessage.lastIndexOf(":")

        if (lastColonIndex > -1) {
          ex.printStackTrace(System.err)

          val scenarioName =
            ex.getShortMessage.substring(0, lastColonIndex).trim

          Alerts.showWarning(
            s"The requested scenario cannot be loaded:\n\n'${scenarioName}'\n\nPlease, ensure that the related JAR file is available in the scenarios directory."
          )

          showScenariosDirectory()
        } else {
          Alerts.showException(ex)
        }
    }

    true
  }

  override protected def doSave(targetFile: Path): Boolean = {
    val document =
      GraphDocument(
        scenario().get,
        designCanvas().get.graph()
      )

    val targetWriter =
      new OutputStreamWriter(
        new FileOutputStream(targetFile.toFile),
        "UTF-8"
      )

    try {
      scenarioRepositoryLock.synchronized {
        xstream.toXML(document, targetWriter)
      }
    } finally {
      targetWriter.close()
    }

    true
  }

  def installPredefinedScenarios(): Unit = {
    App.ensureScenariosDirectory()

    try {
      val existingScenariosJarFile = {
        App.ScenariosDirectory
          .toFile
          .listFiles()
          .find(file =>
            GraphWorkspace
              .PredefinedScenariosJarFileNameRegex
              .matcher(file.getName)
              .matches()
          )
      }


      if (existingScenariosJarFile.nonEmpty) {
        val reinstallOption =
          InputDialogs.askYesNoCancel(
            "The predefined scenarios are already installed.\n\nDo you wish to reinstall them?",
            s"${appInfo.name} - Scenarios"
          )

        if (!reinstallOption.contains(true)) {
          return
        }

        require(
          existingScenariosJarFile.get.delete(),
          s"Cannot delete the predefined scenarios file:\n'${existingScenariosJarFile.get.getAbsolutePath}'"
        )
      }

      new BusyDialog(
        stage,
        "Installing scenarios..."
      ) {
        run {
          downloadPredefinedScenariosJar()
        }
      }
    } catch {
      case ex: Exception =>
        Alerts.showException(ex, alertType = AlertType.Warning)
    }
  }

  private def downloadPredefinedScenariosJar(): Unit = {
    val scenariosApiJsonReader =
      Json.createReader(App.ScenariosApiUrl.openStream())

    try {
      val scenariosApiJson =
        scenariosApiJsonReader.readObject()

      val assets =
        scenariosApiJson.getJsonArray("assets")

      assets.foreach(asset => {
        val assetObject =
          asset.asInstanceOf[JsonObject]

        val assetName =
          assetObject.getString("name")

        val isScenariosJarAsset =
          GraphWorkspace
            .PredefinedScenariosJarFileNameRegex
            .matcher(assetName)
            .matches()

        if (isScenariosJarAsset) {
          val targetFile =
            App.ScenariosDirectory
              .resolve(assetName)

          val sourceUrl =
            new URL(assetObject.getString("browser_download_url"))

          val sourceStream =
            sourceUrl.openStream()

          try {
            Files.copy(sourceStream, targetFile)
          } finally {
            sourceStream.close()
          }

          Platform.runLater {
            Alerts.showInfo("The predefined scenarios have been installed.", s"${appInfo.name} - Scenarios")
          }
        }
      })
    } finally {
      scenariosApiJsonReader.close()
    }
  }

  def showScenariosDirectory(): Unit = {
    try {
      App.ensureScenariosDirectory()
      DesktopUtils.openFile(App.ScenariosDirectory)
    } catch {
      case ex: Exception =>
        Alerts.showException(ex, alertType = AlertType.Warning)
    }
  }
}