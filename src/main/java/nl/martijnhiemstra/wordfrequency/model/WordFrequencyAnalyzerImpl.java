package nl.martijnhiemstra.wordfrequency.model;

import java.util.List;
import java.util.Map;

import nl.martijnhiemstra.wordfrequency.util.WordCountUtil;

/*
 * What counts as a word. A word is any run of [a-zA-Z]+. Everything else is a separator: spaces, punctuation, digits and accented letters. Taken literally, that gives some odd results:
 * don't → don and t
 * hello123world → hello and world
 * café → caf
 */
public class WordFrequencyAnalyzerImpl implements WordFrequencyAnalyzer {

	/**
	 * Calculates the word with the highest frequency
	 * 
	 * @return What is the highest frequency that occurs in the text. If the text is null or empty then 0 is returned
	 */
	@Override
	public int calculateHighestFrequency(String text) {
		/* 
		 * Always start with validation. Always check if text is valid. If text is null or is empty then return 0. This ensures that we don't need to throw exceptions. 
		 * Exceptions should only be used when something happens that isn't expected like a database connection that isn't working or a file that can't be found.
		 */
		if (text == null || text.equals("")) {
			return 0;
		}

		// Get a map of all the words and their counts
		Map<String, Integer> wordFrequenceMap = WordCountUtil.calculateWordfrequenciesInText(text);

		return wordFrequenceMap.values().stream().max(Integer::compareTo).orElse(0);
	}

	/**
	 * Calculates how often a word appears in a text. The text to find must match uppercase and lowercase. So "Test" and "test" counts as 1 word 
	 * 
	 * @return How many times does a word appear in the text
	 */
	@Override
	public int calculateFrequencyForWord(String text, String word) {
		/* 
		 * Always start with validation. Always check if text is valid. If text is null or is empty then return 0. This ensures that we don't need to throw exceptions. 
		 * Exceptions should only be used when something happens that isn't expected like a database connection that isn't working or a file that can't be found.
		 */
		if (text == null || text.equals("") || word == null || word.equals("")) {
			return 0;
		}

		// First get all the found words from the supplied text
		Map<String, Integer> wordFrequenceMap = WordCountUtil.calculateWordfrequenciesInText(text);

		// Loop over the entry set and go looking for the to find word. Once it is has been found immediately return the match count to stop looping over the rest of the words.
		return wordFrequenceMap.entrySet().stream()
			.filter(entry -> entry.getKey().equalsIgnoreCase(word))
			.map(Map.Entry::getValue)
			.findFirst()
			.orElse(0);
	}

	/**
	 * calculateMostFrequentNWords takes a text and a n as input. It finds the nth most matched words. So if a text has a word 6 times, 5 times and 4 times then
	 * with n = 2 will return a list of WordFrequency that contains the word that matches 6 times and 5 times.   
	 */
	@Override
	public List<WordFrequency> calculateMostFrequentNWords(String text, int n) {
		/* 
		 * Always start with validation. Always check if text is valid. If text is null or is empty then return 0. This ensures that we don't need to throw exceptions.
		 * Also check if n is smaller or equals than 0 because in that case the result will also be an empty list 
		 */
		if (text == null || text.equals("") || n <= 0) {
			return List.of();
		}

		// First get all the found words from the supplied text
		Map<String, Integer> wordFrequenceMap = WordCountUtil.calculateWordfrequenciesInText(text);

		// Sort by the key which is the word count. Since it counts up reverse the order.
		// After the stream has been sorted we then need to order each key 
		return wordFrequenceMap.entrySet().stream()
			.sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
				.thenComparing(Map.Entry.comparingByKey()))
	    	.limit(n)
	    	.<WordFrequency>map(entry -> new WordFrequencyImpl(entry.getKey(), entry.getValue()) )
	    	.toList();
	}

}

