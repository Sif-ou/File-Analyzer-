package Func;

import java.util.ArrayList;

public class TextUtils {

	public static String formatWordList( ArrayList<String> words, int n ) {

	    StringBuilder sb = new StringBuilder();
	    int count = 0;

	    for (String word : words) {
	        sb.append('"'+word+'"').append("  ");
	        count++;
	        if (count % n == 0) {
	            sb.append("\n");
	        }
	    }

	    return sb.toString().trim() ;

	}


}
