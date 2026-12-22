package Analysis;

import models.Explorer_Files;
import models.Statistic;

/**
 * Command pattern - CONCRETE COMMAND that delegates the actual work to a Strategy.
 *
 *   CommandHistory (invoker) -> AnalyzeCommand (command) -> AnalysisStrategy (how to analyse)
 *                                                       -> Explorer_Files (receiver)
 *
 * The command owns WHEN and the undo: it saves the file's statistics before running,
 * and puts them back on undo. So undo is a real undo (it restores the previous state,
 * whatever it was), and it is written once here for every analysis.
 */
public class AnalyzeCommand implements Command {

	private final Explorer_Files file ;          // receiver
	private final AnalysisStrategy strategy ;    // the algorithm
	private Statistic before ;                   // state saved for undo

	public AnalyzeCommand ( Explorer_Files file , AnalysisStrategy strategy ) {
		this.file = file ;
		this.strategy = strategy ;
	}

	@Override
	public void execute () {

		before = file.snapshotStats() ;

		try {
			strategy.analyze( file ) ;
		} catch ( RuntimeException e ) {
			file.restoreStats( before ) ;        // a failed analysis leaves the file untouched
			throw e ;
		}

		file.SetStatistics_Cond( false ) ;       // statistics are now available
	}

	@Override
	public void undo () {

		if ( before != null )
			file.restoreStats( before ) ;        // also restores the "empty" flag
	}

}
