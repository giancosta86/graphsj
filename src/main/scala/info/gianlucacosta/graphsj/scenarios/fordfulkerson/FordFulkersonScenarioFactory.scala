package info.gianlucacosta.graphsj.scenarios.fordfulkerson

import info.gianlucacosta.graphsj.sdk.{Scenario, ScenarioFactory}

class FordFulkersonScenarioFactory extends ScenarioFactory {
  override def scenarioName: String =
    FordFulkersonScenario.Name

  override def createScenario: Option[Scenario] =
    Some(new FordFulkersonScenario)
}
