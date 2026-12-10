package higherkindness.rules_scala.workers.common

import sbt.internal.inc.{LoggedReporter as SbtLoggedReporter, ProblemStringFormats}
import xsbti.{Logger, Problem}

class LoggedReporter(logger: Logger, versionString: String) extends SbtLoggedReporter(0, logger) {
  private val problemStringFormats = new ProblemStringFormats {}

  // Scala 3 has great error messages, let's leave those alone, but still add color to the Scala 2 messages
  private val shouldEnhanceMessage = !versionString.startsWith("0.") && !versionString.startsWith("3")

  private def doLog(problem: Problem, colorFunction: String => String): String = {
    val formattedProblem = problemStringFormats.ProblemStringFormat.showLines(problem).mkString("\n")

    if (shouldEnhanceMessage) colorFunction(formattedProblem) else formattedProblem
  }

  /**
   * Zinc's [[SbtLoggedReporter]] displays only the first warning or error at each position. The compiler already
   * suppresses redundant diagnostics itself (unless `-Yshow-suppressed-errors` is passed), so this displays every
   * diagnostic the compiler reports, even when several share a position.
   */
  override def log(problem: Problem): Unit = {
    super.log(problem)

    positions.clear()
  }

  override protected def logError(problem: Problem): Unit = {
    logger.error(() => doLog(problem, Color.Error))
  }
  override protected def logInfo(problem: Problem): Unit = {
    logger.info(() => doLog(problem, Color.Info))
  }
  override protected def logWarning(problem: Problem): Unit = {
    logger.warn(() => doLog(problem, Color.Warning))
  }
}
