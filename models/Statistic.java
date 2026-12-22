package models;

import java.util.ArrayList;
import java.util.HashMap;

import Func.TextUtils;

public class Statistic {

	private boolean statis_empty = true ;
	private int character_count = 0 ;
	private int letter_count = 0 ;
	private int digits_count = 0 ;

	private ArrayList <String> word_table = new ArrayList<>() ;
	private HashMap < String , Integer > word_map = new HashMap<>() ;



	/** Clears only the words (the character / letter / digit counts are kept). */
	public void clearWords () {

		word_table = new ArrayList<>();
		word_map = new HashMap<>() ;
	}

	/** A full, independent copy (used to save the state before a command and restore it on undo). */
	public Statistic copy () {

		Statistic c = new Statistic() ;
		c.statis_empty = this.statis_empty ;
		c.character_count = this.character_count ;
		c.letter_count = this.letter_count ;
		c.digits_count = this.digits_count ;
		c.word_table = new ArrayList<>( this.word_table ) ;
		c.word_map = new HashMap<>( this.word_map ) ;
		return c ;
	}

	public boolean isStatsEmpty () {
		return statis_empty ;
	}

	public void SetStatsCond ( boolean stats ) {
		this.statis_empty = stats ;
	}

	public void setCount_Char ( int character_count ) {
		this.character_count = character_count ;
	}

	public void setCount_Letter ( int letter_count ) {
		this.letter_count = letter_count ;
	}

	public void setCount_Digit ( int digits_count ) {
		this.digits_count = digits_count ;
	}

	public void addWord ( String word ) {

		  this.word_table.add(word) ;
		  this.word_map.put( word, word_map.getOrDefault( word, 0 ) + 1 )  ;

	}

	public String FrequentWord () {

	    int max = 0;
	    StringBuilder result = new StringBuilder();


	    for (HashMap.Entry<String, Integer> entry : word_map.entrySet()) {
	        if (entry.getValue() > max) {
	            max = entry.getValue();
	        }
	    }


	    for (HashMap.Entry<String, Integer> entry : word_map.entrySet()) {
	        if (entry.getValue() == max) {
	            result.append(entry.getKey())
	                  .append(" -> ")
	                  .append(entry.getValue())
	                  .append(", ");
	        }
	    }

	    if (result.length() > 0) {
	        result.setLength(result.length() - 2);
	    }

	    return result.toString();
	}



	public ArrayList<String> UniqueWords () {

	    ArrayList<String> unique = new ArrayList<>();

	    for (HashMap.Entry<String, Integer> entry : word_map.entrySet()) {

	        if (entry.getValue() == 1) {

	            unique.add(entry.getKey());

	        }

	    }

	    return unique;

	}


	public int getCount_Char () {
		return this.character_count ;
	}

	public int getCount_Letter () {
		return this.letter_count ;
	}

	public int getCount_Digits() {
		return this.digits_count ;
	}

	public int getCount_Words () {
		return word_table.size() ;
	}

	@Override
	public String toString () {


		ArrayList<String> check = UniqueWords () ;

		return
				"Characters : " + character_count + "\n" +
				"Letters : " + letter_count + "\n" +
				"Digits : " + digits_count + "\n" +
				"Word : " + word_table.size()  + "\n" +
				"Frequent Word : "+ FrequentWord() + "\n" +
				"Unique Words : "+ ( check == null || check.isEmpty() ? "/" : TextUtils.formatWordList( UniqueWords() , 15 ) ); //UniqueWords().toString() ;
	}

}
