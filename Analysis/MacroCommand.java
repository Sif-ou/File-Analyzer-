package Analysis;

import java.util.List;

/** Command pattern - a COMPOSITE COMMAND: runs several commands in order and undoes them in reverse order. */
public class MacroCommand implements Command {

	private final List<Command> commands ;

	public MacroCommand ( Command... commands ) {
		this.commands = List.of( commands ) ;
	}

	@Override
	public void execute () {
		for ( Command command : commands )
			command.execute() ;
	}

	@Override
	public void undo () {
		for ( int i = commands.size() - 1 ; i >= 0 ; i-- )
			commands.get( i ).undo() ;
	}

}
