package info.gianlucacosta.graphsj.windows.main

import info.gianlucacosta.eighthbridge.fx.{GraphCanvas, VisualGraph}
import info.gianlucacosta.graphsj.sdk.ouputconsoles.TextAreaOutputConsole
import info.gianlucacosta.graphsj.sdk.{Algorithm, OutputConsole}
import info.gianlucacosta.graphsj.{App, ScenarioFactoryRepository}
import info.gianlucacosta.helios.desktop.DesktopUtils
import info.gianlucacosta.helios.fx.app.AppInfo
import info.gianlucacosta.helios.fx.dialogs.about.AboutBox
import info.gianlucacosta.helios.fx.dialogs.{Alerts, InputDialogs}
import info.gianlucacosta.helios.fx.stage.FileChooserOps.FileChooserExtensions
import javafx.beans.Observable
import javafx.beans.binding.Bindings
import javafx.event.EventHandler
import javafx.fxml.FXML
import javafx.scene.input.MouseEvent
import javafx.stage.Stage
import scalafx.Includes._
import scalafx.application.Platform
import scalafx.beans.property.{BooleanProperty, ObjectProperty}
import scalafx.embed.swing.SwingFXUtils
import scalafx.scene.SnapshotParameters
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control._
import scalafx.scene.image.{Image, ImageView}
import scalafx.stage.FileChooser

import java.io._
import java.nio.charset.Charset
import java.nio.file.Files
import java.util.concurrent.Callable
import javax.imageio.ImageIO


object MainWindowController {
  val AppStylesheet = getClass.getResource("MainWindow.css")
}


class MainWindowController {
  private var aboutBox: AboutBox = _

  private var stage: Stage = _
  private var appInfo: AppInfo = _
  private var workspace: GraphWorkspace = _

  def scenarioRepository: ScenarioFactoryRepository =
    workspace.scenarioRepository


  def scenarioRepository_=(newValue: ScenarioFactoryRepository): Unit =
    workspace.scenarioRepository = newValue


  def setup(stage: Stage, appInfo: AppInfo, scenarioFactoryRepository: ScenarioFactoryRepository): Unit = {
    this.stage =
      stage

    this.appInfo =
      appInfo


    Platform.runLater {
      aboutBox = new AboutBox(appInfo)
    }


    val scenarioFileChooser: FileChooser = {
      val fileChooser =
        new FileChooser

      fileChooser.extensionFilters.setAll(
        new FileChooser.ExtensionFilter("Scenario", s"*${App.DefaultExtension}")
      )

      fileChooser.title =
        appInfo.name

      fileChooser
    }

    workspace =
      new GraphWorkspace(appInfo, stage, scenarioFactoryRepository, scenarioFileChooser) {
        bindEvents()

        designCanvas.onInvalidate {
          workspace.designCanvas().foreach(designCanvas => {
            designCanvas.graph.addListener((graphObservable: Observable) => {
              workspace.setModified()
            })

            graphCanvasPane.content =
              designCanvas

            designCanvas.requestFocus()

            designCanvas.addEventHandler(MouseEvent.ANY, new EventHandler[MouseEvent] {
              override def handle(event: MouseEvent): Unit = {
                designCanvas.requestFocus()

                event.consume()
              }
            })
          })

          ()
        }
      }


    stage.title <== Bindings.createStringBinding(new Callable[String] {
      override def call(): String = {
        String.format("%s%s%s",
          appInfo.name,

          workspace.documentFileOption.get.map(path =>
            s" - ${path.getFileName}"
          ).getOrElse(
            ""
          ),

          if (workspace.modified.get) " *" else ""
        )
      }
    },

      workspace.documentFileOption,
      workspace.modified
    )

    setupMenusAndToolbar()
  }


  private val runState =
    ObjectProperty[RunState](NotRunning)

  private val running =
    BooleanProperty(false)

  running <==
    runState =!= NotRunning


  running.addListener((o: javafx.beans.value.ObservableValue[_ <: java.lang.Boolean], oldValue: java.lang.Boolean, newValue: java.lang.Boolean) => {
    if (newValue != oldValue) {
      if (running()) {
        consoleArea.clear()

        val scenarioName =
          workspace.scenario().get.name

        consoleArea.appendText("-" * scenarioName.length)
        consoleArea.appendText("\n")
        consoleArea.appendText(scenarioName)
        consoleArea.appendText("\n")
        consoleArea.appendText("-" * scenarioName.length)
        consoleArea.appendText("\n")
        consoleArea.appendText("\n")

        algorithm =
          workspace.scenario().get.createAlgorithm()

        stepIndex =
          0

        runtimeCanvasProperty() =
          Some(
            new GraphCanvas {
              controller() =
                workspace.scenario().get.createRuntimeController()

              graph() =
                designGraph

              minWidth =
                GraphWorkspace.MinCanvasWidth

              minHeight =
                GraphWorkspace.MinCanvasHeight
            }
          )

        graphCanvasPane.content =
          runtimeCanvas.get
      } else {
        graphCanvasPane.content =
          workspace.designCanvas().get
      }
    }
  })


  private val runtimeCanvasProperty =
    ObjectProperty[Option[GraphCanvas]](None)


  def runtimeCanvas: Option[GraphCanvas] =
    runtimeCanvasProperty.get


  def runtimeCanvas(newValue: Option[GraphCanvas]): Unit = {
    runtimeCanvasProperty.set(newValue)
  }


  runtimeCanvasProperty.addListener((observable: Observable) => {
    runtimeCanvas.foreach(runtimeCanvas => {
      runtimeCanvas.requestFocus()

      runtimeCanvas.addEventHandler(MouseEvent.ANY, new EventHandler[MouseEvent] {
        override def handle(event: MouseEvent): Unit = {
          runtimeCanvas.requestFocus()

          event.consume()
        }
      })
    })

    ()
  })


  private var algorithm: Algorithm = _
  private var stepIndex: Int = _


  private def designGraph: VisualGraph =
    workspace.designCanvas().get.graph()

  private def designGraph_=(newGraph: VisualGraph): Unit =
    workspace.designCanvas().get.graph() = newGraph


  private def runtimeGraph: VisualGraph =
    runtimeCanvasProperty().get.graph()

  private def runtimeGraph_=(newGraph: VisualGraph): Unit = {
    runtimeCanvasProperty().get.graph() =
      newGraph

    runtimeCanvasProperty().get.fullRender()
  }

  private lazy val outputConsole: OutputConsole =
    new TextAreaOutputConsole(consoleArea)

  private lazy val consoleFileChooser: FileChooser = {
    val fileChooser =
      new FileChooser

    fileChooser.extensionFilters.setAll(
      new FileChooser.ExtensionFilter("Text file", "*.txt"),
      new FileChooser.ExtensionFilter("Any file", "*.*")
    )

    fileChooser.title =
      "Save console output..."

    fileChooser
  }

  private lazy val exportAsImageFileChooser: FileChooser = {
    val fileChooser =
      new FileChooser

    fileChooser.extensionFilters.setAll(
      new FileChooser.ExtensionFilter("PNG image", "*.png")
    )

    fileChooser.title =
      "Export as image..."

    fileChooser
  }


  private def setupMenusAndToolbar(): Unit = {
    val scenarioProperty =
      workspace.scenario


    newMenuItem.disable <==
      running

    bindButton(newButton, newMenuItem)


    openMenuItem.disable <==
      running

    bindButton(openButton, openMenuItem)


    saveMenuItem.disable <==
      (scenarioProperty === None) || running || (!workspace.modified)

    bindButton(saveButton, saveMenuItem)


    saveAsMenuItem.disable <==
      (scenarioProperty === None) || running

    bindButton(saveAsButton, saveAsMenuItem)


    exportAsImageMenuItem.disable <==
      (scenarioProperty === None)


    fullRunMenuItem.disable <==
      (scenarioProperty === None) || (runState === InFullRun) || (runState === Finished)

    bindButton(fullRunButton, fullRunMenuItem)


    runStepMenuItem.disable <==
      (scenarioProperty === None) || (runState === InFullRun) || (runState === Finished)

    bindButton(runStepButton, runStepMenuItem)


    stopRunMenuItem.disable <==
      (scenarioProperty === None) || (runState === NotRunning) || (runState === InFullRun)

    bindButton(stopRunButton, stopRunMenuItem)


    editMenu.disable <==
      (scenarioProperty === None) || running


    scenarioMenu.disable <==
      (scenarioProperty === None) || running


    runMenu.disable <==
      (scenarioProperty === None)


    bindButton(helpButton, helpMenuItem)


    bindButton(aboutButton, aboutMenuItem)
  }


  private def bindButton(button: Button, menuItem: MenuItem): Unit = {
    val buttonId =
      button.id()

    val actionName =
      buttonId.substring(0, buttonId.lastIndexOf("Button"))

    val expectedMenuItemId =
      actionName + "MenuItem"

    if (menuItem.id() != expectedMenuItemId) {
      throw new IllegalArgumentException(
        s"'${menuItem.id()}' should be named '${expectedMenuItemId}' instead"
      )
    }


    val actionImage =
      new Image(getClass.getResourceAsStream(
        s"actionIcons/${actionName}.png"
      ))

    menuItem.graphic =
      new ImageView(actionImage)

    button.graphic =
      new ImageView(actionImage)


    button.disable <==
      menuItem.disable

    button.onAction <==
      menuItem.onAction


    button.tooltip = new scalafx.scene.control.Tooltip() {
      text <==
        menuItem.text
    }
  }

  /*
   * ACTIONS
   */
  def newScenario(): Unit = {
    if (workspace.newDocument()) {
      workspace.setModified()
    }
  }


  def openScenario(): Unit = {
    workspace.openDocument()
  }


  def saveScenario(): Unit = {
    workspace.saveDocument()
  }


  def saveScenarioAs(): Unit = {
    workspace.saveAsDocument()
  }


  def exportCurrentGraphAsImage(): Unit = {
    val imageFile =
      exportAsImageFileChooser.smartSave(stage)

    if (imageFile == null) {
      return
    }

    try {
      val image =
        if (running())
          runtimeCanvas.get.snapshot(
            new SnapshotParameters(),
            null
          )
        else
          workspace.designCanvas().get.snapshot(
            new SnapshotParameters(),
            null
          )

      ImageIO.write(
        SwingFXUtils.fromFXImage(image, null),
        "png",
        imageFile.toFile
      )

      Alerts.showInfo("Graph exported successfully.")
    } catch {
      case ex: Exception =>
        ex.printStackTrace(System.err)

        Platform.runLater {
          Alerts.showException(ex, alertType = AlertType.Warning)
        }
    }
  }


  def exitProgram(): Unit = {
    workspace.closeStage()
  }


  def selectAll(): Unit = {
    designGraph =
      designGraph.selectAll
  }


  def saveConsoleAs(): Unit = {
    val chosenFile =
      consoleFileChooser.smartSave(stage)

    if (chosenFile == null) {
      return
    }

    try {
      Files.write(
        chosenFile,
        consoleArea.getText().getBytes(Charset.forName("utf-8"))
      )
    } catch {
      case ex: IOException =>
        Alerts.showException(ex, alertType = AlertType.Warning)
    }
  }


  def clearConsole(): Unit = {
    consoleArea.clear()
  }


  def showScenarioName(): Unit = {
    Alerts.showInfo(
      workspace.scenario().get.name,
      "Scenario name"
    )
  }

  def showScenarioHelp(): Unit = {
    workspace.scenario().get.showHelp()
  }


  def showScenarioSettings(): Unit = {
    workspace.scenario().get.showSettings(designGraph.downcast).foreach(newGraph =>
      workspace.designCanvas() = Some(
        new GraphCanvas {
          controller() =
            workspace
              .scenario()
              .get
              .createDesignController()

          graph() =
            newGraph
        }
      )
    )
  }


  def run(): Unit = {
    runState() =
      InFullRun

    val scenario =
      workspace.scenario().get

    runtimeGraph =
      scenario.createRuntimeGraph(
        designGraph.downcast,
        algorithm.asInstanceOf[scenario.TAlgorithm]
      )

    var executedSteps =
      0

    val runStepsBeforePausing =
      workspace.scenario().get.runStepsBeforePausing


    while (internalRunStep()) {
      executedSteps += 1

      if (runStepsBeforePausing > 0 && executedSteps % runStepsBeforePausing == 0) {
        InputDialogs.askYesNoCancel(s"The algorithm has already performed ${executedSteps} steps.\n\nDo you wish to continue?") match {
          case Some(true) =>
          //Just do nothing

          case _ =>
            runState() =
              Finished

            return
        }
      }
    }
  }


  def runStep(): Unit = {
    if (runState() != InStepRun) {
      runState() =
        InStepRun

      val scenario =
        workspace.scenario().get

      runtimeGraph =
        scenario.createRuntimeGraph(
          designGraph.downcast,
          algorithm.asInstanceOf[scenario.TAlgorithm]
        )
    }

    internalRunStep()
  }


  private def internalRunStep(): Boolean = {
    try {
      val (newGraph, canProceed) =
        algorithm.runStep(stepIndex, runtimeGraph.downcast, outputConsole)

      require(newGraph != null)

      runtimeGraph =
        newGraph

      if (canProceed) {
        stepIndex +=
          1

        true
      } else {
        runState() =
          Finished

        false
      }
    } catch {
      case ex: Exception =>
        ex.printStackTrace(System.err)

        Alerts.showException(ex, alertType = AlertType.Warning)

        runState() =
          NotRunning

        false
    }
  }


  def stopRun(): Unit = {
    runState() =
      NotRunning
  }


  def installPredefinedScenarios(): Unit = {
    //TODO!
    //workspace.installPredefinedScenarios()
    Alerts.showInfo("The predefined scenarios are already installed, in this pre-release version!")
  }

  def showScenariosDirectory(): Unit = {
    //TODO!
    //workspace.showScenariosDirectory()
    Alerts.showInfo("The predefined scenarios are already installed, in this pre-release version!")
  }


  def showHelp(): Unit = {
    DesktopUtils.openBrowser(appInfo.website)
  }


  def showAboutBox(): Unit = {
    aboutBox.showAndWait()
  }


  @FXML
  var graphCanvasPane: javafx.scene.control.ScrollPane = _


  @FXML
  var consoleArea: javafx.scene.control.TextArea = _


  @FXML
  var newMenuItem: javafx.scene.control.MenuItem = _

  @FXML
  var openMenuItem: javafx.scene.control.MenuItem = _

  @FXML
  var saveMenuItem: javafx.scene.control.MenuItem = _

  @FXML
  var saveAsMenuItem: javafx.scene.control.MenuItem = _


  @FXML
  var exportAsImageMenuItem: javafx.scene.control.MenuItem = _


  @FXML
  var editMenu: javafx.scene.control.Menu = _


  @FXML
  var scenarioMenu: javafx.scene.control.Menu = _


  @FXML
  var runMenu: javafx.scene.control.Menu = _

  @FXML
  var fullRunMenuItem: javafx.scene.control.MenuItem = _

  @FXML
  var runStepMenuItem: javafx.scene.control.MenuItem = _

  @FXML
  var stopRunMenuItem: javafx.scene.control.MenuItem = _


  @FXML
  var installPredefinedScenariosMenuItem: javafx.scene.control.MenuItem = _


  @FXML
  var helpMenuItem: javafx.scene.control.MenuItem = _

  @FXML
  var aboutMenuItem: javafx.scene.control.MenuItem = _


  @FXML
  var newButton: javafx.scene.control.Button = _

  @FXML
  var openButton: javafx.scene.control.Button = _

  @FXML
  var saveButton: javafx.scene.control.Button = _

  @FXML
  var saveAsButton: javafx.scene.control.Button = _


  @FXML
  var fullRunButton: javafx.scene.control.Button = _

  @FXML
  var runStepButton: javafx.scene.control.Button = _

  @FXML
  var stopRunButton: javafx.scene.control.Button = _


  @FXML
  var helpButton: javafx.scene.control.Button = _

  @FXML
  var aboutButton: javafx.scene.control.Button = _
}