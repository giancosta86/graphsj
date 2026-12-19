package info.gianlucacosta.graphsj.sdk

import info.gianlucacosta.helios.collections.CollectionsSmartFormat._
import info.gianlucacosta.helios.maths.DoubleUtils._

/**
 * Text output console
 */
trait OutputConsole {
  /**
   * Prints the string representation of a value
   *
   * @param value
   */
  def write(value: Any)

  /**
   * Prints the string representation of a value, followed by a newline character
   *
   * @param value
   */
  def writeln(value: Any)

  /**
   * Prints a newline character
   */
  def writeln()

  /**
   * Prints out "<description> = <value>", formatting the value as follows:
   *
   * * Double (and Weight): via Numbers.smartString()
   * * Seq: as [A, B, C, ...]
   * * Set: as {A, B, C, ---}
   */
  def writeln(description: String, value: Any): Unit = {
    val formattedValue =
      value match {
        case floating: Double =>
          floating.toSmartString

        case seq: Seq[_] =>
          seq.toSmartString

        case set: Set[_] =>
          set.toSmartString

        case _ =>
          value.toString
      }

    writeln(s"${description} = ${formattedValue}")
  }

  def writeFramed(text: String, frameChar: Char): Unit = {
    val frameLine =
      frameChar.toString * text.length

    writeln(frameLine)
    writeln(text)
    writeln(frameLine)
    writeln()
  }

  /**
   * Prints a header
   *
   * @param header The header text
   */
  def writeHeader(header: String): Unit =
    writeFramed(header, '=')

  /**
   * Prints a subheader.
   *
   * @param subHeader The subheader text
   */
  def writeSubHeader(subHeader: String): Unit =
    writeFramed(subHeader, '-')

  /**
   * Prints a line that should be emphasized.
   *
   * @param line The line to emphasize
   */
  def writeEmphasized(line: String): Unit = {
    writeln()
    writeln(s"*** ${line} ***")
    writeln()
  }
}
