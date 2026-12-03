package nl.martijnhiemstra.wordfrequency.model;

/**
 * WordFrequencyImpl contains the found word and how many times it occurs. I have chosen to make the class immutable since any 
 * WordFrequencyImpl object wont change after the initial value setting 
 */
public class WordFrequencyImpl implements WordFrequency {

	private final String word;
	
	private final int frequency;
	
	public WordFrequencyImpl(String word, int frequency) {
		super();
		this.word = word;
		this.frequency = frequency;
	}

	@Override
	public String getWord() {
		return word;
	}

	@Override
	public int getFrequency() {
		return frequency;
	}

}
