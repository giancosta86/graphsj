package info.gianlucacosta.graphsj

import info.gianlucacosta.graphsj.windows.main.MainWindowController
import info.gianlucacosta.helios.desktop.DesktopUtils
import info.gianlucacosta.helios.fx.app.{AppBase, AppInfo, AppMain, SplashStage}
import javafx.fxml.FXMLLoader
import javafx.stage.Stage
import scalafx.application.Platform
import scalafx.scene.Scene
import scalafx.scene.layout.BorderPane

import java.io.File
import java.net.URL
import java.nio.file.{Files, Path}

//TODO! The algorithm-termination button should have a green check - in lieu of the stop sign - when the solution is reached!
object App extends AppMain[App](classOf[App]) {
  //TODO! Hardwire the current version here!
  val ScenariosApiUrl =
    new URL("https://api.github.com/repos/giancosta86/graphsJ-scenarios/releases/latest")

  private val MajorVersion =
    AppInfo.version.split('.').head

  private val
    extensionSuffix: String =
      if (AppInfo.release)
        ""
      else
        "-SNAPSHOT"

  val DefaultExtension =
    s".gj${MajorVersion}${extensionSuffix}"

  val ScenariosDirectory: Path =
    DesktopUtils.homeDirectory.get
      .resolve(
        s".${AppInfo.name}${MajorVersion}"
      )

  def ensureScenariosDirectory(): Unit = {
    Files.createDirectories(ScenariosDirectory)
  }
}

class App extends AppBase(AppInfo) {
  override def startup(appInfo: AppInfo, splashStage: SplashStage, primaryStage: Stage): Unit = {
    App.ensureScenariosDirectory()

    val loader =
      new FXMLLoader(
        classOf[MainWindowController].getResource("MainWindow.fxml")
      )

    val rootComponent: javafx.scene.layout.BorderPane =
      loader.load()

    val mainWindowController =
      loader.getController.asInstanceOf[MainWindowController]

    val scenarioRepository =
      new ScenarioFactoryRepository(App.ScenariosDirectory)

    mainWindowController.setup(primaryStage, appInfo, scenarioRepository)

    val scene = new Scene {
      root =
        new BorderPane(rootComponent)
    }

    Platform.runLater {
      primaryStage.setMaximized(true)

      primaryStage.setScene(scene)
    }
  }
}
