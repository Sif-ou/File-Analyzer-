package Analysis;

import models.Explorer_Files;

/** Strategy pattern - CONCRETE STRATEGY: counts characters, letters and digits. */
public class CharacterAnalysis implements AnalysisStrategy {

	@Override
	public void analyze ( Explorer_Files file ) {

		String content = file.getConent();
		int letters = 0, digits = 0, others = 0;

		for ( int i = 0; i < content.length(); i++ ) {
			char c = content.charAt(i);
			if ( Character.isLetter(c) ) letters++;
			else if ( Character.isDigit(c) ) digits++;
			else others++;
		}

		file.setStatistics( letters + digits + others , letters , digits ) ;
	}

}
