package models;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

/**
 * Factory Method pattern - CONCRETE CREATOR of Folder.
 * Fills the folder recursively with its sub-folders and allowed files.
 *
 * It only knows the children's creators through the NodeCreator type: for each child
 * it asks every creator "canCreate(child)?" and lets the first one that says yes build it.
 * The loop never changes when a new kind of node is added; only the list below does
 * (a new creator is registered in the constructor).
 */
public class FolderCreator extends NodeCreator<Folder> {

	private final List<NodeCreator<? extends FileNode>> childCreators ;

	public FolderCreator () {
		childCreators = List.of( this , new FileCreator() ) ;   // a folder's children: sub-folders or files
	}

	/** Only real directories (symbolic links are skipped so a link loop can never recurse forever). */
	@Override
	public boolean canCreate ( File f ) {
		return f != null && f.isDirectory() && ! Files.isSymbolicLink( f.toPath() ) ;
	}

	@Override
	protected Folder createNode ( File directory ) {

		Folder folder = new Folder( directory.getName() , directory.getAbsolutePath() ) ;

		File [] children = directory.listFiles() ;

		if ( children != null )
			for ( File child : children )
				for ( NodeCreator<? extends FileNode> creator : childCreators )
					if ( creator.canCreate( child ) ) {
						folder.add( creator.build( child ) ) ;     // polymorphic: FileNode, file or folder
						break ;
					}

		return folder ;
	}

}
