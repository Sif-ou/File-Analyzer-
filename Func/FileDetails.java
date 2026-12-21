package Func;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;

public class FileDetails {

	private static void line ( StringBuilder sb , String label , Object value ) {
		sb.append( label ).append( " : " ).append( value ).append( "\n" ) ;
	}

	public static StringBuilder getAllDetails ( File file ) {

		StringBuilder content = new StringBuilder () ;

		line( content , "FILE NAME" , file.getName() ) ;
		line( content , "PARENT" , file.getParent() != null ? file.getParent() : "/" ) ;
		line( content , "ABSOLUTE PATH" , file.getAbsolutePath() ) ;
		line( content , "IS FILE" , file.isFile() ) ;
		line( content , "FILE EXISTS" , file.exists() ) ;
		line( content , "IS DIRECTORY" , file.isDirectory() ) ;
		line( content , "IS HIDDEN" , file.isHidden() ) ;
		line( content , "SIZE IN BYTES" , file.length() ) ;
		line( content , "SIZE IN MB" , String.format( "%.3f" , file.length() / ( 1024.0 * 1024.0 ) ) ) ;
		line( content , "CAN READ" , file.canRead() ) ;
		line( content , "CAN BE EXECUTED" , file.canExecute() ) ;
		line( content , "STRING" , file.toString() ) ;

		URI uri = file.toURI() ;
		line( content , "URI" , uri ) ;

		try {
			line( content , "URL" , uri.toURL() ) ;
		} catch ( MalformedURLException e ) {
			line( content , "URL" , "/" ) ;
		}

		return content ;
	}

}
