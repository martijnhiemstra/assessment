package nl.martijnhiemstra.wordfrequency.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import nl.martijnhiemstra.wordfrequency.model.WordFrequency;
import nl.martijnhiemstra.wordfrequency.model.WordFrequencyAnalyzer;
import nl.martijnhiemstra.wordfrequency.model.WordFrequencyImpl;

/*
 * Since the WordFrequencyAnalyzer is injected into the WordRestController it can be replaced by a mock. This way only the
 * WordRestController is tested: does it pass the parameters on to the WordFrequencyAnalyzer and does it return its result.
 * The word counting itself is tested in WordFrequencyAnalyzerImplTest and the endpoints on a running server in WordRestControllerIT.
 */
@ExtendWith(MockitoExtension.class)
public class WordRestControllerTest {

	@Mock
	private WordFrequencyAnalyzer wordFrequencyAnalyzer;

	// Mockito creates the WordRestController and injects the mock into the @Inject field
	@InjectMocks
	private WordRestController wordRestController;

	/*
	 * calculateHighestFrequency tests
	 */
	@Test
	public void test_calculateHighestFrequency_returnsResultOfAnalyzer() {
		// Use a value the real analyzer would never return for this text so we know the mock is used
		when(wordFrequencyAnalyzer.calculateHighestFrequency("hello world world")).thenReturn(42);

		assertEquals(42, wordRestController.calculateHighestFrequency("hello world world"));

		verify(wordFrequencyAnalyzer).calculateHighestFrequency("hello world world");
		verifyNoMoreInteractions(wordFrequencyAnalyzer);
	}

	/*
	 * calculateFrequencyForWord tests
	 */
	@Test
	public void test_calculateFrequencyForWord_returnsResultOfAnalyzer() {
		when(wordFrequencyAnalyzer.calculateFrequencyForWord("hello world world", "world")).thenReturn(42);

		assertEquals(42, wordRestController.calculateFrequencyForWord("hello world world", "world"));

		verify(wordFrequencyAnalyzer).calculateFrequencyForWord("hello world world", "world");
		verifyNoMoreInteractions(wordFrequencyAnalyzer);
	}

	/*
	 * calculateMostFrequentNWords tests
	 */
	@Test
	public void test_calculateMostFrequentNWords_returnsResultOfAnalyzer() {
		List<WordFrequency> analyzerResult = List.of(new WordFrequencyImpl("world", 2), new WordFrequencyImpl("hello", 1));
		when(wordFrequencyAnalyzer.calculateMostFrequentNWords("hello world world", 2)).thenReturn(analyzerResult);

		List<WordFrequency> result = wordRestController.calculateMostFrequentNWords("hello world world", 2);

		// The controller must return the list of the analyzer as is, without copying or changing it
		assertSame(analyzerResult, result);

		verify(wordFrequencyAnalyzer).calculateMostFrequentNWords("hello world world", 2);
		verifyNoMoreInteractions(wordFrequencyAnalyzer);
	}

}
