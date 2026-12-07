package info.gianlucacosta.graphsj.scenarios.tsp

import info.gianlucacosta.graphsj.sdk.ScenarioFactory

class TspScenarioFactory extends ScenarioFactory {
  override def scenarioName: String =
    TspScenario.Name

  override def createScenario: Option[TspScenario] =
    Some(new TspScenario)
}
