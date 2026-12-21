package models;

import java.util.List;

import javafx.scene.control.TreeItem;

/**
 * Composite pattern - the COMPONENT.
 * Anything shown in the tree (a file or a folder) is a FileNode,
 * so the rest of the code can treat both the same way.
 */
public abstract class FileNode {

	private final TreeItem<String> treeItem ;

	protected FileNode ( String name ) {
		this.treeItem = new TreeItem<>( name ) ;
	}

	public TreeItem<String> getTreeItem () { return treeItem ; }

	public String getName () { return treeItem.getValue() ; }

	/** Is this node a Composite (folder) or a Leaf (file)? */
	public abstract boolean isFolder () ;

	/** Every file below this node. A file returns itself, a folder returns all its files. */
	public abstract List<Explorer_Files> collectFiles () ;

	/** Finds the node that owns the given tree item (this node or one below it), or null. */
	public FileNode findByTreeItem ( TreeItem<?> item ) {
		return treeItem == item ? this : null ;
	}

}
