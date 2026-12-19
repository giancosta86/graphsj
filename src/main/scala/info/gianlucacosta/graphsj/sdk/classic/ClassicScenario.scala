package info.gianlucacosta.graphsj.sdk.classic

import info.gianlucacosta.eighthbridge.fx.{DefaultStyles, GraphCanvasController}
import info.gianlucacosta.graphsj.sdk.Scenario
import info.gianlucacosta.graphsj.sdk.classic.design.{ClassicDesignLink, ClassicDesignVertex}
import info.gianlucacosta.graphsj.sdk.classic.runtime.ClassicRuntimeController
import info.gianlucacosta.helios.desktop.DesktopUtils
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

object ClassicScenario {
  private val WebsiteUrl =
    "https://github.com/giancosta86/graphsj-scenarios"

  private val StylesResourceUrl =
    getClass.getResource("ClassicStyles.css")
}

abstract class ClassicScenario extends Scenario {
  override type TDesignVertex <:
    ClassicDesignVertex

  override type TDesignLink <:
    ClassicDesignLink

  protected var verbose: Boolean =
    true

  override def stylesheets: List[String] =
    List(
      DefaultStyles.resourceUrl,
      ClassicScenario.StylesResourceUrl
    )
      .map(_.toExternalForm)

  override def showHelp(): Unit = {
    DesktopUtils.openBrowser(ClassicScenario.WebsiteUrl)
  }

  //TODO! What if I wanted to adjust GraphCanvas after setting the options?
  override def showSettings(designGraph: TDesignGraph): Option[TDesignGraph] = {
    InputDialogs
      .askYesNoCancel(
        message=
          "Make the algorithm verbose?",
        header=
          "Algorithm settings"
      )
      .foreach(requestedVerbose =>
        verbose =
          requestedVerbose
      )

    None //TODO! When returning Some(designGraph), the graph canvas shrinks!
  }

  override def runStepsBeforePausing: Int =
    0

  override def createRuntimeController(): GraphCanvasController =
    new ClassicRuntimeController
}
