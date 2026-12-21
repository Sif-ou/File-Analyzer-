package models;

import java.io.File;

/**
 * Factory Method pattern - CONCRETE CREATOR of the virtual "default" folder
 * (the folder that holds files opened one by one). It has no file on disk,
 * so it ignores its argument: the facade calls it with build( null ).
 */
public class DefaultFolderCreator extends NodeCreator<Folder> {

	@Override
	protected Folder createNode ( File ignored ) {
		return new Folder( Folder.DEFAULT_NAME , Folder.DEFAULT_NAME ) ;
	}

}
