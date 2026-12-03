package nl.martijnhiemstra.wordfrequency.rest;

import java.util.List;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import nl.martijnhiemstra.wordfrequency.model.WordFrequency;
import nl.martijnhiemstra.wordfrequency.model.WordFrequencyAnalyzer;
import nl.martijnhiemstra.wordfrequency.model.WordFrequencyAnalyzerImpl;

@Path("word")
public class WordRestController {

	private final WordFrequencyAnalyzer wordFrequencyAnalyzer = new WordFrequencyAnalyzerImpl();

	// http://localhost:9080/api/word/highest?text=hello%20world%20world%20world%20world%20world
	
	@GET
    @Produces({MediaType.APPLICATION_JSON})
    @Path("/highest")
    public int calculateHighestFrequency(
    	@DefaultValue("") @QueryParam("text") String text
    ) {
		return wordFrequencyAnalyzer.calculateHighestFrequency(text);
    }
	
	// http://localhost:9080/api/word/freq?text=hello%20world%20world%20world%20world%20world&word=hello

	@GET
    @Produces({MediaType.APPLICATION_JSON})
    @Path("/freq")
    public int calculateFrequencyForWord(
    	@DefaultValue("") @QueryParam("text") String text,
    	@DefaultValue("") @QueryParam("word") String word
    ) {
		return wordFrequencyAnalyzer.calculateFrequencyForWord(text, word);
    }
	
	// http://localhost:9080/api/word/freqN?text=hello%20world%20world%20world%20world%20world&n=2
	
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
