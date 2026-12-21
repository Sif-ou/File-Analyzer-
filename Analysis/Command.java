package Analysis;

/**
 * Command pattern - the COMMAND interface.
 * A command is bound to its receiver (the file) when it is created,
 * and knows how to run itself and how to undo itself.
 */
public interface Command {

	void execute () ;

	void undo () ;

}
