package models;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Composite pattern - the LEAF.
 * Command pattern - the RECEIVER (the analysis commands work on its statistics).
 *
 * The constructor is package-private: the only way to build a file node
 * from outside the package is FileCreator.
 */
public class Explorer_Files extends FileNode {


	private File file ;
	private StringBuilder content ;
	private Statistic state = new Statistic() ;



	private static String [] file_type = { ".txt" , ".cpp" , ".html" ,".css" ,
			                        ".js" , ".java" ,".xml" } ;

	// package-private on purpose (no "public"): use FileCreator
	Explorer_Files ( File file ) {
		super( file.getName() ) ;
		this.file = file ;
	}


	@Override
	public boolean isFolder () { return false ; }

	@Override
	public List<Explorer_Files> collectFiles () {
		return List.of( this ) ;
	}


	/** Clears only the word statistics (the character counts are kept). */
	public void resetWords () {
		state.clearWords() ;
	}

	/** A copy of the current statistics, taken by a command before it changes them (used for undo). */
	public Statistic snapshotStats () {
		return state.copy() ;
	}

	/** Puts back statistics saved with snapshotStats() (used for undo). */
	public void restoreStats ( Statistic saved ) {
		this.state = saved.copy() ;
	}

	public File getFile () {
		return file ;
	}

	public String getConent () {

		if ( content == null )
			return "/" ;
		else
			return content.toString() ;

	}

	public void SetContent ( StringBuilder content ) {
		this.content = content ;
	}


	public static String getFilesTypes () {
		return	Arrays.toString( file_type ).toUpperCase() ;
	}

	public static boolean isFileAllowed ( File file ) {

		String type = file.getName().toLowerCase()  ;

		for ( String end_with : file_type )
			if ( type.endsWith( end_with ) )
			  return true ;

		return false ;

	}

	/** true = no statistics computed yet. */
	public boolean isStatistics_Empty () {

		return state.isStatsEmpty();

	}

	public void SetStatistics_Cond ( boolean state ) {
		this.state.SetStatsCond(state);
	}

	public void setStatistics ( int character_count , int letter_count , int digits_count ) {
		state.setCount_Char(character_count);
		state.setCount_Digit(digits_count);
		state.setCount_Letter(letter_count);
	}

	public void setWord_Statistics ( String word ) {
		state.addWord(word);
	}

	public String getStatisitcs () {

		return state.toString() ;
	}

}
