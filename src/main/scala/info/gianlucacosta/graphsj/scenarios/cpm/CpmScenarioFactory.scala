package info.gianlucacosta.graphsj.scenarios.cpm

import info.gianlucacosta.graphsj.sdk.ScenarioFactory

class CpmScenarioFactory extends ScenarioFactory {
  override def scenarioName: String =
    CpmScenario.Name

  override def createScenario: Option[CpmScenario] =
    Some(new CpmScenario)
}
