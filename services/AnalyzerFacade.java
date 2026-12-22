package services;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;

import Analysis.AnalysisStrategy;
import Analysis.AnalyzeCommand;
import Analysis.CharacterAnalysis;
import Analysis.Command;
import Analysis.CommandHistory;
import Analysis.MacroCommand;
import Analysis.WordCount;
import Func.FileDetails;
import Func.FileLoader;
import models.DefaultFolderCreator;
import models.Explorer_Files;
import models.FileCreator;
import models.Folder;
import models.FolderCreator;
import models.NodeCreator;

/**
 * Facade pattern.
 * One simple entry point that hides several collaborating classes:
 * the Factory Method creators, FileLoader (reading), the analysis commands + strategies,
 * CommandHistory (undo / redo) and FileDetails.
 * The controller talks to this class only: it never imports any of them.
 */
public final class AnalyzerFacade {

	// Factory Method: the creators are used through the NodeCreator type only
	private final NodeCreator<Explorer_Files> fileCreator          = new FileCreator() ;
	private final NodeCreator<Folder>         folderCreator        = new FolderCreator() ;
	private final NodeCreator<Folder>         defaultFolderCreator = new DefaultFolderCreator() ;

	// Strategy: the analyses run for a "full analysis" (stateless, so shared by every command)
	private static final List<AnalysisStrategy> FULL_ANALYSIS =
			List.of( new CharacterAnalysis() , new WordCount() ) ;

	// Command: the invoker
	private final CommandHistory history = new CommandHistory() ;


	/* ------------------------------ loading ------------------------------ */

	/** Can this file be opened? The answer comes from the file creator, the single owner of that rule. */
	public boolean canLoad ( File file ) {
		return fileCreator.canCreate( file ) ;
	}

	public String allowedFileTypes () {
		return Explorer_Files.getFilesTypes() ;
	}


	/** Creates a file node and loads its content. progress goes from 0.0 to 1.0. */
	public Explorer_Files loadFile ( File file , DoubleConsumer progress ) throws IOException {

		Explorer_Files document = fileCreator.build( file ) ;

		long total = Math.max( 1 , file.length() ) ;
		document.SetContent( FileLoader.read( file , bytes -> progress.accept( (double) bytes / total ) ) ) ;

		progress.accept( 1.0 ) ;
		return document ;
	}


	/** Creates a folder node (recursively) and loads the content of every file in it. */
	public Folder loadFolder ( File directory , DoubleConsumer progress ) throws IOException {

		Folder folder = folderCreator.build( directory ) ;
		List<Explorer_Files> files = folder.collectFiles() ;

		long sum = 0 ;
		for ( Explorer_Files f : files ) sum += f.getFile().length() ;
		final long total = Math.max( 1 , sum ) ;

		long done = 0 ;
		for ( Explorer_Files f : files ) {

			final long before = done ;
			f.SetContent( FileLoader.read( f.getFile() , bytes -> progress.accept( (double) ( before + bytes ) / total ) ) ) ;
			done += f.getFile().length() ;
		}

		progress.accept( 1.0 ) ;
		return folder ;
	}


	/** The virtual "default" folder that holds files opened one by one. */
	public Folder createDefaultFolder () {
		return defaultFolderCreator.build( null ) ;
	}


	/* ------------------------------ analysis ------------------------------ */

	/** One file = one MacroCommand of AnalyzeCommands, one per strategy. */
	private Command fullAnalysisOf ( Explorer_Files file ) {

		List<Command> steps = new ArrayList<>() ;
		for ( AnalysisStrategy strategy : FULL_ANALYSIS )
			steps.add( new AnalyzeCommand( file , strategy ) ) ;

		return new MacroCommand( steps.toArray( new Command[0] ) ) ;
	}


	/**
	 * Runs the full analysis of one file through the command history.
	 * Does nothing when the file was already analysed. Safe to call from a background thread.
	 */
	public synchronized void analyze ( Explorer_Files file ) {

		if ( file.isStatistics_Empty() )
			history.run( fullAnalysisOf( file ) ) ;
	}


	/**
	 * Multi-analysis: every file that is not analysed yet, as ONE history entry
	 * (a MacroCommand of MacroCommands), so one undo cancels the whole batch.
	 */
	public synchronized void analyzeAll ( List<Explorer_Files> files ) {

		List<Command> batch = new ArrayList<>() ;
		for ( Explorer_Files f : files )
			if ( f.isStatistics_Empty() )
				batch.add( fullAnalysisOf( f ) ) ;

		if ( ! batch.isEmpty() )
			history.run( new MacroCommand( batch.toArray( new Command[0] ) ) ) ;
	}


	/* ------------------------------ undo / redo ------------------------------ */

	public void undo () { history.undo() ; }

	public void redo () { history.redo() ; }

	public boolean canUndo () { return history.canUndo() ; }

	public boolean canRedo () { return history.canRedo() ; }

	/** Call when files leave the tree, so undo / redo never act on a file that is gone. */
	public void clearHistory () { history.clear() ; }


	/* ------------------------------ details ------------------------------ */

	public String details ( File file ) {
		return FileDetails.getAllDetails( file ).toString() ;
	}

}
