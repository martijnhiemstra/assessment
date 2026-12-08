package nl.martijnhiemstra.wordfrequency.model;

import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import nl.martijnhiemstra.wordfrequency.util.WordCountUtil;

/*
 * What counts as a word. A word is any run of [a-zA-Z]+. Everything else is a separator: spaces, punctuation, digits and accented letters. Taken literally, that gives some odd results:
 * don't → don and t
 * hello123world → hello and world
 * café → caf
 */
@ApplicationScoped
public class WordFrequencyAnalyzerImpl implements WordFrequencyAnalyzer {

	/**
	 * Returns the highest frequency of any word in the text.
	 * 
	 * @param text The sentence to find the most frequent word in. If null or blank then 0 is returned.
	 * 
	 * @return What is the highest frequency that occurs in the text. If the text is null or blank then 0 is returned
	 */
	@Override
	public int calculateHighestFrequency(String text) {
		/* 
		 * Always start with validation. Always check if text is valid. If text is null or blank then return 0. This ensures that we don't need to throw exceptions. 
		 * Exceptions should only be used when something happens that isn't expected like a database connection that isn't working or a file that can't be found.
		 */
		if (text == null || text.isBlank()) {
			return 0;
		}

		// Get all the found words from the supplied text and their counts
		Map<String, Integer> wordFrequenceMap = WordCountUtil.calculateWordfrequenciesInText(text);

		return wordFrequenceMap.values().stream().max(Integer::compareTo).orElse(0);
	}

	/**
	 * Calculates how often a word appears in a text. The text to find matches upper and lower case.
	 * So "Test" and "test" counts as 1 word. 
	 * 
	 * @param text The sentence to find the word in. If null or blank then 0 is returned.
	 * @param word The word to find in the sentence. If null or blank then 0 is returned.
	 * 
	 * @return How many times does a word appear in the text
	 */
	@Override
	public int calculateFrequencyForWord(String text, String word) {
		/* 
		 * Always start with validation. Always check if text is valid. If text is null or is empty then return 0. This ensures that we don't need to throw exceptions. 
		 * Exceptions should only be used when something happens that isn't expected like a database connection that isn't working or a file that can't be found.
		 */
		if (text == null || text.isBlank() || word == null || word.isBlank()) {
			return 0;
		}

		// Get all the found words from the supplied text and their counts
		Map<String, Integer> wordFrequenceMap = WordCountUtil.calculateWordfrequenciesInText(text);

		// Convert the map into an entry stream and find the very first entry where the word matches the 
		// key as lower case. Its for this reason that wordFrequenceMap.get(word) wont work because 
		// it needs to match ignore case
		return wordFrequenceMap.entrySet().stream()
			.filter(entry -> entry.getKey().equalsIgnoreCase(word))
			.map(Map.Entry::getValue)
			.findFirst()
			.orElse(0);
	}

	/**
	 * calculateMostFrequentNWords takes a text and a n as input. It finds the most matched words
	 * based on the n parameter and ties are sorted alphabetically. 
	 * 
	 * So if a text has a word 6 times, 5 times and 4 times then
	 * with n = 2 will return a list of WordFrequency that contains the word that matches 6 times and 5 times.   
	 * 
     * @param text The sentence to find the word in. If null or blank then an empty list is returned
     * @param n Find this amount of WordFrequency sorted by word count
	 * 
	 * @return A list of WordFrequency sorted by the word count and where the word count is the same it 
	 * is sorted by the word its self. 
	 */
	@Override
	public List<WordFrequency> calculateMostFrequentNWords(String text, int n) {
		/* 
		 * Always start with validation. Always check if text is valid. If text is null or is empty then return 0. This ensures that we don't need to throw exceptions.
		 * Also check if n is smaller or equals than 0 because in that case the result will also be an empty list 
		 */
		if (text == null || text.isBlank() || n <= 0) {
			return List.of();
		}

		// Get all the found words from the supplied text and their counts
		Map<String, Integer> wordFrequenceMap = WordCountUtil.calculateWordfrequenciesInText(text);

		// First sort by the map entries value which is the word count and then if words have the 
		// same word count then sort by the actual word. After that reverse the order since the word
		// count sort counts upwards. Limit the result by the nth amount and then convert the 
		// hashmap into a list of WordFrequency by creating a WordFrequencyImpl per Map entry
		return wordFrequenceMap.entrySet().stream()
			.sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
				.thenComparing(Map.Entry.comparingByKey()))
	    	.limit(n)
	    	.<WordFrequency>map(entry -> new WordFrequencyImpl(entry.getKey(), entry.getValue()) )
	    	.toList();
	}

}

