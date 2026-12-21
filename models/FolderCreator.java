package models;

import java.io.File;
import java.util.List;

/**
 * Factory Method pattern - CONCRETE CREATOR of Folder.
 * Fills the folder recursively with its sub-folders and allowed files.
 *
 * It only knows the children's creators through the NodeCreator type: for each child
 * it asks every creator "canCreate(child)?" and lets the first one that says yes build it.
 * Adding a new kind of node later = adding one creator to the list, this loop does not change.
 */
public class FolderCreator extends NodeCreator<Folder> {

	private static final List<NodeCreator<? extends FileNode>> CHILD_CREATORS =
			List.of( new FolderCreator() , new FileCreator() ) ;

	/** Only existing directories. */
	@Override
	public boolean canCreate ( File f ) {
		return f != null && f.isDirectory() ;
	}

	@Override
	protected Folder createNode ( File directory ) {

		Folder folder = new Folder( directory.getName() , directory.getAbsolutePath() ) ;

		File [] children = directory.listFiles() ;

		if ( children != null )
			for ( File child : children )
				for ( NodeCreator<? extends FileNode> creator : CHILD_CREATORS )
					if ( creator.canCreate( child ) ) {
						folder.add( creator.build( child ) ) ;     // polymorphic: FileNode, file or folder
						break ;
					}

		return folder ;
	}

}
