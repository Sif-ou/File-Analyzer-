package Analysis;

import java.util.List;

/** Command pattern - a COMPOSITE COMMAND: runs several commands in order and undoes them in reverse order. */
public class MacroCommand implements Command {

	private final List<Command> commands ;

	public MacroCommand ( Command... commands ) {
		this.commands = List.of( commands ) ;
	}

	/** If a step fails, the steps already done are undone (in reverse order) and the error is rethrown. */
	@Override
	public void execute () {

		int done = 0 ;

		try {
			for ( Command command : commands ) {
				command.execute() ;
				done++ ;
			}
		} catch ( RuntimeException e ) {
			for ( int i = done - 1 ; i >= 0 ; i-- )
				commands.get( i ).undo() ;
			throw e ;
		}
	}

	@Override
	public void undo () {
		for ( int i = commands.size() - 1 ; i >= 0 ; i-- )
			commands.get( i ).undo() ;
	}

}
