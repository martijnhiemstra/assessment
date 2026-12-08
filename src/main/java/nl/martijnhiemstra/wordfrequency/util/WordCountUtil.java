package nl.martijnhiemstra.wordfrequency.util;

import java.util.HashMap;
import java.util.Map;

/**
 * By putting this method in a utility class we use the DRY principal just in case if in the 
 * future more code needs to do a word count. I could have put this code in the 
 * WordFrequencyAnalyzerImpl class however the method calculateWordfrequenciesInText fits 
 * more in a utility class. 
 */
public class WordCountUtil {

	/**
	 * This returns a Map with the found word as key and the frequency of that word as its value
	 *   
	 * @param text The text to get the word frequency count from. If null or blank then an empty map is returned.
	 *  
	 * @return If text is null or blank a empty Map is returned and otherwise a Map is returned
	 * with the found word as key and the word count as value 
	 */
	public static Map<String, Integer> calculateWordfrequenciesInText(String text) {
		/* 
		 * Always check if text is valid. If text is null or is empty then return an empty map. This ensures that we don't need to throw exceptions. 
		 */
		if (text == null || text.isBlank()) {
			return Map.of();
		}

		// Use a hash map for the word frequency map. A hash map uses hash code on the key for quick lookups. The key is a string which works perfect with 
		// hash code since string has a hash code implementation.
		Map<String, Integer> wordFrequenceMap = new HashMap<>();

		// Use regexp to get the found words. This returns an array of found words. It is important to use the ^ character to indicate that everything else than a to z must be split 
		String[] splitWords = text.split("[^a-zA-Z]+");

		for (int i = 0; i < splitWords.length; i++) {
			// Get the next found word
			String splitWord = splitWords[i].toLowerCase();

			// Use the getOrDefault method to find an existing word count or if the word hasn't been found then return 0 count  
			int wordCount = wordFrequenceMap.getOrDefault(splitWord, 0);
			
			// Update the wordFrequenceMap for the found word by 1. 
			wordFrequenceMap.put(splitWord, wordCount + 1);

			// Another way of doing this is in a 1 liner. 1 is the start value if the text doesn't exist in the map yet and the Integer::sum adds 1 the existing key / value pair of text  
//			wordFrequenceMap.merge(splitWord, 1, Integer::sum);
		}

		// Return the word frequency map.
		return wordFrequenceMap;
	}

}
