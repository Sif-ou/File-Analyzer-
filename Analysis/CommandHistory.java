package Analysis;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Command pattern - the INVOKER.
 * Runs commands, remembers them, and offers undo / redo.
 * Methods are synchronized because multi-analysis calls it from several threads.
 */
public class CommandHistory {

	private final Deque<Command> undoStack = new ArrayDeque<>() ;
	private final Deque<Command> redoStack = new ArrayDeque<>() ;

	public synchronized void run ( Command command ) {
		command.execute() ;
		undoStack.push( command ) ;
		redoStack.clear() ;
	}

	public synchronized void undo () {
		if ( undoStack.isEmpty() ) return ;
		Command command = undoStack.pop() ;
		command.undo() ;
		redoStack.push( command ) ;
	}

	public synchronized void redo () {
		if ( redoStack.isEmpty() ) return ;
		Command command = redoStack.pop() ;
		command.execute() ;
		undoStack.push( command ) ;
	}

	public synchronized boolean canUndo () { return ! undoStack.isEmpty() ; }

	public synchronized boolean canRedo () { return ! redoStack.isEmpty() ; }

	/** Forgets everything (used when files are removed, so undo never acts on a file that is gone). */
	public synchronized void clear () {
		undoStack.clear() ;
		redoStack.clear() ;
	}

}
