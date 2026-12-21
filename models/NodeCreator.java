package models;

import java.io.File;
import java.util.Objects;

/**
 * Factory Method pattern - the CREATOR.
 *
 * createNode(...) is the FACTORY METHOD: it is abstract, and each subclass
 * (ConcreteCreator) decides which concrete product it builds.
 *
 * build(...) is the creator's operation. It does the work that is the same for
 * every product (check the input, check the result) and calls the factory method
 * in the middle, without knowing which concrete class it gets back.
 *
 * Product = FileNode, ConcreteProducts = Explorer_Files and Folder.
 * Their constructors are package-private, so only the creators (same package) can use them.
 */
public abstract class NodeCreator<T extends FileNode> {

	/** The factory method: subclasses decide what to create. */
	protected abstract T createNode ( File f ) ;

	/**
	 * Can this creator build a node for this file? Each concrete creator answers for itself,
	 * so a caller can pick the right creator through the NodeCreator type only.
	 */
	public boolean canCreate ( File f ) {
		return true ;
	}

	/** Operation that uses the factory method. */
	public final T build ( File f ) {

		if ( ! canCreate( f ) )
			throw new IllegalArgumentException( getClass().getSimpleName() + " cannot create a node for: " + f ) ;

		return Objects.requireNonNull( createNode( f ) , "createNode returned null" ) ;
	}

}
