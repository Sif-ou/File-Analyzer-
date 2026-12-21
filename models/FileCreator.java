package models;

import java.io.File;

/** Factory Method pattern - CONCRETE CREATOR of Explorer_Files (a leaf). */
public class FileCreator extends NodeCreator<Explorer_Files> {

	/** Only regular files of an allowed type (.txt, .java ...). */
	@Override
	public boolean canCreate ( File f ) {
		return f != null && f.isFile() && Explorer_Files.isFileAllowed( f ) ;
	}

	@Override
	protected Explorer_Files createNode ( File file ) {
		return new Explorer_Files( file ) ;          // content is loaded later by the caller
	}

}
