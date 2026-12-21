package Analysis;

import models.Explorer_Files;

/**
 * Strategy pattern - the STRATEGY interface for analyses.
 *
 * A strategy only knows HOW to analyse a file (the algorithm).
 * It knows nothing about history, undo or redo: that is AnalyzeCommand's job.
 * Adding a new analysis (lines, sentences...) = one new class implementing this,
 * with no change to the commands, the history or the facade's undo logic.
 */
public interface AnalysisStrategy {

	void analyze ( Explorer_Files file ) ;

}
