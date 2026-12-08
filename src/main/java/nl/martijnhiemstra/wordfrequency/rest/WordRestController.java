package nl.martijnhiemstra.wordfrequency.rest;

import java.util.List;

import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import nl.martijnhiemstra.wordfrequency.model.WordFrequency;
import nl.martijnhiemstra.wordfrequency.model.WordFrequencyAnalyzer;

/**
 * WordRestController makes the three methods of the WordFrequencyAnalyzer available as REST endpoints under /api/word.
 * All endpoints use GET, take their input as query parameters and return JSON. The text must be URL encoded, so a space
 * becomes %20.
 */
@Path("word")
public class WordRestController {

	// Replaced manually creating a WordFrequencyAnalyzer with dependency injection which is 
	// so much more better since we create loose coupling, high cohesion
	@Inject
	private WordFrequencyAnalyzer wordFrequencyAnalyzer;

	/**
	 * Returns the highest frequency of any word in the text.
	 * 
	 * Example: {@code http://localhost:9080/api/word/highest?text=hello%20world%20world%20world%20world%20world}
	 * returns 5 since world appears 5 times.
	 * 
	 * @param text The text to find the most frequent word in. If the parameter is missing, null or blank then 0 is returned.
	 * 
	 * @return The highest frequency that occurs in the text as JSON
	 */
	@GET
    @Produces({MediaType.APPLICATION_JSON})
    @Path("/highest")
    public int calculateHighestFrequency(
    	@DefaultValue("") @QueryParam("text") String text
    ) {
		return wordFrequencyAnalyzer.calculateHighestFrequency(text);
    }
	
	/**
	 * Returns how often a word appears in a text. Matching ignores upper and lower case, so "Hello" and "hello" are the
	 * same word.
	 * 
	 * Example: {@code http://localhost:9080/api/word/freq?text=hello%20world%20world%20world%20world%20world&word=hello}
	 * returns 1 since hello appears 1 time.
	 * 
	 * @param text The text to find the word in. If the parameter is missing, null or blank then 0 is returned.
	 * @param word The word to find in the text. If the parameter is missing, null or blank then 0 is returned.
	 * 
	 * @return How many times the word appears in the text as JSON
	 */
	@GET
    @Produces({MediaType.APPLICATION_JSON})
    @Path("/freq")
    public int calculateFrequencyForWord(
    	@DefaultValue("") @QueryParam("text") String text,
    	@DefaultValue("") @QueryParam("word") String word
    ) {
		return wordFrequencyAnalyzer.calculateFrequencyForWord(text, word);
    }
	
	/**
	 * Returns the n most frequent words in the text. The words are returned in lower case and sorted by the word count,
	 * highest first. Where the word count is the same the words are sorted alphabetically.
	 * 
	 * Example: {@code http://localhost:9080/api/word/freqN?text=hello%20world%20world%20world%20world%20world&n=2}
	 * returns [{"frequency":5,"word":"world"},{"frequency":1,"word":"hello"}].
	 * 
	 * If n is not a number, for example n=abc, then the server returns a 404 Not Found. This is the default behaviour of
	 * Jakarta REST when a query parameter can't be converted to its Java type.
	 * 
	 * @param text The text to find the words in. If the parameter is missing, null or blank then an empty list is returned.
	 * @param n The amount of words to return. If the parameter is missing or n is 0 or smaller then an empty list is returned.
	 * 
	 * @return A list of WordFrequency as JSON, sorted by the word count and where the word count is the same sorted by
	 * the word itself
	 */
	@GET
    @Produces({MediaType.APPLICATION_JSON})
    @Path("/freqN")
    public List<WordFrequency> calculateMostFrequentNWords(
    	@DefaultValue("") @QueryParam("text") String text,
    	@DefaultValue("0") @QueryParam("n") int n
    ) {
		return wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);
    }

}
