package info.gianlucacosta.graphsj.scenarios.spp

import info.gianlucacosta.graphsj.sdk.ScenarioFactory

class SppScenarioFactory extends ScenarioFactory {
  override def scenarioName: String =
    SppScenario.Name

  override def createScenario: Option[SppScenario] =
    Some(new SppScenario)
}