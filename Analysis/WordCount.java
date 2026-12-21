package Analysis;

import models.Explorer_Files;

/** Strategy pattern - CONCRETE STRATEGY: builds the word statistics (count, frequent, unique). */
public class WordCount implements AnalysisStrategy {

	@Override
	public void analyze ( Explorer_Files file ) {

		file.resetWords() ;                      // always start clean: no doubled counts

		String text = file.getConent();
		StringBuilder word = new StringBuilder();

		for ( int i = 0; i < text.length(); i++ ) {
			char c = text.charAt(i);
			if ( Character.isLetterOrDigit(c) ) word.append(c);
			else if ( word.length() > 0 ) { file.setWord_Statistics( word.toString() ); word.setLength(0); }
		}

		if ( word.length() > 0 ) file.setWord_Statistics( word.toString() );   // last word
	}

}
