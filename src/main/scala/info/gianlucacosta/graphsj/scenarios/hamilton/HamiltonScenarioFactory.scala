package info.gianlucacosta.graphsj.scenarios.hamilton

import info.gianlucacosta.graphsj.sdk.ScenarioFactory

class HamiltonScenarioFactory extends ScenarioFactory {
  override def scenarioName: String =
    HamiltonScenario.Name

  override def createScenario: Option[HamiltonScenario] =
    Some(new HamiltonScenario)
}