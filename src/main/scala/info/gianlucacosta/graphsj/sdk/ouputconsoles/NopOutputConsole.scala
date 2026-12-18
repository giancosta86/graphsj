package info.gianlucacosta.graphsj.sdk.ouputconsoles

import info.gianlucacosta.graphsj.sdk.OutputConsole

/**
 * OutputConsole implementation doing just nothing
 */
object NopOutputConsole extends OutputConsole {
  override def write(value: Any): Unit = {}

  override def writeln(value: Any): Unit = {}

  override def writeln(): Unit = {}
}
