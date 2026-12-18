package info.gianlucacosta.graphsj.sdk.ouputconsoles

import info.gianlucacosta.graphsj.sdk.OutputConsole

/**
 * OutputConsole implementation whose text can be inspected.
 *
 * Very useful for testing.
 */
class BufferedOutputConsole extends OutputConsole {
  private val stringBuilder =
    new StringBuilder

  override def write(value: Any): Unit =
    stringBuilder.append(value)

  override def writeln(value: Any): Unit = {
    stringBuilder.append(value)
    stringBuilder.append("\n")
  }

  override def writeln(): Unit =
    stringBuilder.append("\n")

  override def toString: String =
    stringBuilder.toString()

  def withNonEmptyText(textConsumer: (String) => Unit): Unit = {
    val text =
      toString

    if (text.nonEmpty) {
      textConsumer(text)
    }
  }
}
