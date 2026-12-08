package nl.martijnhiemstra.wordfrequency.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class WordFrequencyAnalyzerImplTest {

	// Since the WordFrequencyAnalyzerImpl has no properties, in other words stateless, create a single WordFrequencyAnalyzerImpl here. 
	// During testing this saves time creating a new object.
	private final WordFrequencyAnalyzer wordFrequencyAnalyzer = new WordFrequencyAnalyzerImpl();

	/*
	 * calculateHighestFrequency tests
	 */
	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" ", "   ", "   1234   ", "  , ! @ # "})
	public void test_calculateHighestFrequency_withNullText(String text) {
		assertEquals(0, wordFrequencyAnalyzer.calculateHighestFrequency(text));
	}

	@Test
	public void test_calculateHighestFrequency_withSingleWordInText() {
		assertEquals(1, wordFrequencyAnalyzer.calculateHighestFrequency("abcdef"));
		assertEquals(1, wordFrequencyAnalyzer.calculateHighestFrequency("test"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"This is a test", "Dont try 23456 this at home", "Don't try this at home"})
	public void test_calculateHighestFrequency_withMultipleWordsInText(String text) {
		assertEquals(1, wordFrequencyAnalyzer.calculateHighestFrequency(text));
	}

	@ParameterizedTest
	@ValueSource(strings = {"This is a this test", "Dont try 23456 this at dont home"})
	public void test_calculateHighestFrequency_withMultipleSimalarWordsInText(String text) {
		assertEquals(2, wordFrequencyAnalyzer.calculateHighestFrequency(text));
	}

	@ParameterizedTest
	@ValueSource(strings = {"This is a this test. This is a word this time will match this very often. Th1234is doesnt match this."})
	public void test_calculateHighestFrequency_withHugeMatchSimalarWordsInText(String text) {
		assertEquals(6, wordFrequencyAnalyzer.calculateHighestFrequency(text));
	}

	/*
	 * calculateWordfrequenciesInText tests
	 */
	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" ", "   ", "   1234   ", "  , ! @ # "})
	public void test_calculateWordfrequenciesInText_withNullAndEmptyAndBlankText(String text) {
		assertEquals(0, wordFrequencyAnalyzer.calculateFrequencyForWord(text, "Word"));
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" ", "   ", "   3456   ", "  , ! @ # "})
	public void test_calculateWordfrequenciesInText_withNullAndEmptyAndBlankWord(String word) {
		assertEquals(0, wordFrequencyAnalyzer.calculateFrequencyForWord("Tetxt", word));
	}

	@Test
	public void test_calculateFrequencyForWord_withSingleWordNotMatchingText() {
		assertEquals(0, wordFrequencyAnalyzer.calculateFrequencyForWord("abcd", "bcde"));
	}

	@Test
	public void test_calculateFrequencyForWord_withSingleWordMatchingText() {
		assertEquals(1, wordFrequencyAnalyzer.calculateFrequencyForWord("abcd", "abcd"));
	}

	@Test
	public void test_calculateFrequencyForWord_withMutlipleWordsNotMatchingText() {
		String testWord = "This is a test";

		assertEquals(0, wordFrequencyAnalyzer.calculateFrequencyForWord(testWord, "iss"));
		assertEquals(0, wordFrequencyAnalyzer.calculateFrequencyForWord(testWord, "Thiss"));
		assertEquals(0, wordFrequencyAnalyzer.calculateFrequencyForWord(testWord, "is a"));
	}

	@Test
	public void test_calculateFrequencyForWord_withMutlipleWordsMatchingText() {
		String testWord = "This is a very long test of words. I want to test this so I can count the word this";

		assertEquals(1, wordFrequencyAnalyzer.calculateFrequencyForWord("This is a test", "test"));
		assertEquals(1, wordFrequencyAnalyzer.calculateFrequencyForWord("This is a test", "IS"));
		assertEquals(1, wordFrequencyAnalyzer.calculateFrequencyForWord("This is a test", "A"));
		assertEquals(1, wordFrequencyAnalyzer.calculateFrequencyForWord("This is a test", "This"));
		assertEquals(1, wordFrequencyAnalyzer.calculateFrequencyForWord("This is a test", "THIS"));
		assertEquals(1, wordFrequencyAnalyzer.calculateFrequencyForWord("This is a test", "THis"));
		assertEquals(1, wordFrequencyAnalyzer.calculateFrequencyForWord("This is a test", "THIs"));

		assertEquals(3, wordFrequencyAnalyzer.calculateFrequencyForWord(testWord, "this"));
		assertEquals(3, wordFrequencyAnalyzer.calculateFrequencyForWord(testWord, "THIS"));
		assertEquals(3, wordFrequencyAnalyzer.calculateFrequencyForWord(testWord, "This"));

		assertEquals(2, wordFrequencyAnalyzer.calculateFrequencyForWord(testWord, "TEST"));
		assertEquals(2, wordFrequencyAnalyzer.calculateFrequencyForWord(testWord, "test"));
	}
	
	/*
	 * calculateMostFrequentNWords tests
	 */
	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" ", "   ", "   126789 4578 6.9   ", "  , ! @ # "})
	public void test_calculateMostFrequentNWords_withNullAndEmptyAndBlankText(String text) {
		assertEquals(0, wordFrequencyAnalyzer.calculateMostFrequentNWords(text, 10).size());
	}

	@Test
	public void test_calculateMostFrequentNWords_withTextandnIsZeroOrNegative() {
		assertEquals(0, wordFrequencyAnalyzer.calculateMostFrequentNWords("abcdefgh", 0).size());
		assertEquals(0, wordFrequencyAnalyzer.calculateMostFrequentNWords("abcdefgh", -100).size());
	}

	@Test
	public void test_calculateMostFrequentNWords_withTextandnIsLargerThanZero() {
		String testWord = "This is a very long test of words. I want to test this so I can count the word this.";

		assertEquals(1, wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 1).size());
		assertEquals("this", wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 1).get(0).getWord());
		assertEquals(3, wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 1).get(0).getFrequency());

		assertEquals(3, wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 3).size());
		assertEquals("this", wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 3).get(0).getWord());
		assertEquals(3, wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 3).get(0).getFrequency());
		assertEquals("i", wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 3).get(1).getWord());
		assertEquals(2, wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 3).get(1).getFrequency());
		assertEquals("test", wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 3).get(2).getWord());
		assertEquals(2, wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 3).get(2).getFrequency());
	}

	/*
	 * Checks the complete sort order: first by frequency (highest first), then words with the same frequency in alphabetical order.
	 * The text contains 16 distinct words: "this" 3 times, "i" and "test" 2 times and 13 words once. n is larger than the number of
	 * distinct words so all words are returned and every tie is visible in the result.
	 */
	@Test
	public void test_calculateMostFrequentNWords_withSortingAndFrequencyTested() {
		String testWord = "This is a very long test of words. I want to test this so I can count the word this.";

		List<WordFrequency> result = wordFrequencyAnalyzer.calculateMostFrequentNWords(testWord, 100);

		assertEquals(16, result.size());

		// Frequency 3
		assertEquals("this", result.get(0).getWord());
		assertEquals(3, result.get(0).getFrequency());

		// Frequency 2, sorted alphabetically
		assertEquals("i", result.get(1).getWord());
		assertEquals(2, result.get(1).getFrequency());
		assertEquals("test", result.get(2).getWord());
		assertEquals(2, result.get(2).getFrequency());

		// Frequency 1, sorted alphabetically
		assertEquals("a", result.get(3).getWord());
		assertEquals(1, result.get(3).getFrequency());
		assertEquals("can", result.get(4).getWord());
		assertEquals(1, result.get(4).getFrequency());
		assertEquals("count", result.get(5).getWord());
		assertEquals(1, result.get(5).getFrequency());
		assertEquals("is", result.get(6).getWord());
		assertEquals(1, result.get(6).getFrequency());
		assertEquals("long", result.get(7).getWord());
		assertEquals(1, result.get(7).getFrequency());
		assertEquals("of", result.get(8).getWord());
		assertEquals(1, result.get(8).getFrequency());
		assertEquals("so", result.get(9).getWord());
		assertEquals(1, result.get(9).getFrequency());
		assertEquals("the", result.get(10).getWord());
		assertEquals(1, result.get(10).getFrequency());
		assertEquals("to", result.get(11).getWord());
		assertEquals(1, result.get(11).getFrequency());
		assertEquals("very", result.get(12).getWord());
		assertEquals(1, result.get(12).getFrequency());
		assertEquals("want", result.get(13).getWord());
		assertEquals(1, result.get(13).getFrequency());
		assertEquals("word", result.get(14).getWord());
		assertEquals(1, result.get(14).getFrequency());
		assertEquals("words", result.get(15).getWord());
		assertEquals(1, result.get(15).getFrequency());
	}

	
}
