package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javafx.scene.control.TreeItem;

/**
 * Composite pattern - the COMPOSITE.
 * A folder is a FileNode that contains other FileNodes (files or folders).
 *
 * The constructor is package-private: use FolderCreator (or DefaultFolderCreator).
 */
public class Folder extends FileNode {

	public static final String DEFAULT_NAME = "default" ;

	private final List<FileNode> children = new ArrayList<>() ;
	private final String abstPath ;
	private boolean connected = false ;


	// package-private on purpose (no "public")
	Folder ( String name , String abstPath ) {
		super( name ) ;
		this.abstPath = abstPath ;
	}

	/** Adds the child AND its tree item, so the model and the tree never get out of sync. */
	public void add ( FileNode child ) {
		children.add( child ) ;
		getTreeItem().getChildren().add( child.getTreeItem() ) ;
	}

	/** Removes the child AND its tree item. */
	public void remove ( FileNode child ) {
		children.remove( child ) ;
		getTreeItem().getChildren().remove( child.getTreeItem() ) ;
	}

	public List<FileNode> getChildren () {
		return Collections.unmodifiableList( children ) ;
	}

	@Override
	public boolean isFolder () { return true ; }

	@Override
	public List<Explorer_Files> collectFiles () {
		List<Explorer_Files> result = new ArrayList<>() ;
		for ( FileNode child : children )
			result.addAll( child.collectFiles() ) ;      // same call for files and sub-folders
		return result ;
	}

	@Override
	public FileNode findByTreeItem ( TreeItem<?> item ) {

		FileNode self = super.findByTreeItem( item ) ;
		if ( self != null ) return self ;

		for ( FileNode child : children ) {
			FileNode found = child.findByTreeItem( item ) ;
			if ( found != null ) return found ;
		}
		return null ;
	}


	/** The folder (this one or one below it) that directly contains the given node, or null. */
	public Folder findParentOf ( FileNode node ) {

		for ( FileNode child : children ) {

			if ( child == node ) return this ;

			if ( child.isFolder() ) {
				Folder found = ( (Folder) child ).findParentOf( node ) ;
				if ( found != null ) return found ;
			}
		}
		return null ;
	}


	public String getAbsPath () {
		return this.abstPath ;
	}

	public void Connected() {
		connected = true ;
	}

	public void DisConnected() {
		connected = false ;
	}

	public boolean isConnected () {
		return connected ;
	}
}
