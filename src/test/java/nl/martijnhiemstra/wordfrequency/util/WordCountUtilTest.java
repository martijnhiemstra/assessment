package nl.martijnhiemstra.wordfrequency.util;

// Import important methods as static instead of calling them with the class  
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class WordCountUtilTest {
	

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" ", "   "})
	public void test_calculateWordfrequenciesInText_withNullText(String text) {
		assertEquals(0, WordCountUtil.calculateWordfrequenciesInText(text).size());
	}
	
	@Test
	public void test_calculateWordfrequenciesInText_withSingleWord() {
		Map<String, Integer> result = WordCountUtil.calculateWordfrequenciesInText("abcd");

		// Test the word count and verify abcd is found
		assertEquals(1, result.size());
		assertEquals(1, result.get("abcd"));

		// Test that a non existing word doesn't exist. Map returns null when get is called with a key that doesn't exist
		assertNull(result.get("test"));
	}

	@Test
	public void test_calculateWordfrequenciesInText_withMultipleWord() {
		Map<String, Integer> result = WordCountUtil.calculateWordfrequenciesInText("This is a test");

		assertEquals(4, result.size());
		assertEquals(1, result.get("this"));
		assertEquals(1, result.get("is"));
		assertEquals(1, result.get("a"));
		assertEquals(1, result.get("test"));

		assertNull(result.get("This"));
		assertNull(result.get("Is"));
		assertNull(result.get("TEST"));
		assertNull(result.get("is a"));
	}

	@Test
	public void test_calculateWordfrequenciesInText_withMultipleSameWords() {
		Map<String, Integer> result = WordCountUtil.calculateWordfrequenciesInText("This is a very long test of words. I want to test this so I can count the word this");

		assertEquals(16, result.size());
		assertEquals(1, result.get("is"));
		assertEquals(1, result.get("a"));
		assertEquals(1, result.get("very"));
		assertEquals(1, result.get("long"));
		assertEquals(2, result.get("test"));
		assertEquals(1, result.get("of"));
		assertEquals(1, result.get("words"));
		assertEquals(2, result.get("i"));
		assertEquals(1, result.get("want"));
		assertEquals(1, result.get("to"));
		assertEquals(3, result.get("this"));
		assertEquals(1, result.get("so"));
		assertEquals(1, result.get("can"));
		assertEquals(1, result.get("count"));
		assertEquals(1, result.get("the"));
		assertEquals(1, result.get("word"));

		assertNull(result.get("I"));
		assertNull(result.get("This"));
		assertNull(result.get("TEST"));
	}

}
