package nl.martijnhiemstra.wordfrequency.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;

/**
 * Integration tests for the REST endpoints. They run against a real Open Liberty server, which Maven starts before and stops
 * after the integration-test phase ('mvn verify'). This checks what the unit tests can't: the URL paths, the default values of
 * the query parameters, the JSON output and the HTTP status codes.
 */
class WordRestControllerIT {

	private static final String TEXT = "The sun shines over the lake";

	@BeforeAll
	static void setUp() {
		RestAssured.baseURI = "http://localhost";
		RestAssured.port = Integer.getInteger("http.port", 9080);
		RestAssured.basePath = "/api/word";
	}

	/*
	 * /highest
	 */
	@Test
	void highest_returnsHighestFrequency() {
		given().queryParam("text", TEXT)
		.when().get("/highest")
		.then().statusCode(200)
			.contentType(ContentType.JSON)
			.body(equalTo("2"));
	}

	@Test
	void highest_withoutTextParameter_returnsZero() {
		given()
		.when().get("/highest")
		.then().statusCode(200)
			.body(equalTo("0"));
	}

	@Test
	void highest_withOnlySeparators_returnsZero() {
		given().queryParam("text", "  , ! 123 ")
		.when().get("/highest")
		.then().statusCode(200)
			.body(equalTo("0"));
	}

	/*
	 * /freq
	 */
	@Test
	void freq_isCaseInsensitive() {
		given().queryParam("text", TEXT)
			.queryParam("word", "tHE")
		.when().get("/freq")
		.then().statusCode(200)
			.contentType(ContentType.JSON)
			.body(equalTo("2"));
	}

	@Test
	void freq_unknownWord_returnsZero() {
		given().queryParam("text", TEXT)
			.queryParam("word", "moon")
		.when().get("/freq")
		.then().statusCode(200)
			.body(equalTo("0"));
	}

	@Test
	void freq_withoutWordParameter_returnsZero() {
		given().queryParam("text", TEXT)
		.when().get("/freq")
		.then().statusCode(200)
			.body(equalTo("0"));
	}

	/*
	 * /freqN
	 */
	@Test
	void freqN_returnsExampleFromAssignment() {
		given().queryParam("text", TEXT)
			.queryParam("n", 3)
		.when().get("/freqN")
		.then().statusCode(200)
			.contentType(ContentType.JSON)
			.body("word", contains("the", "lake", "over"))
			.body("frequency", contains(2, 1, 1));
	}

	@Test
	void freqN_withNLargerThanNumberOfWords_returnsAllWords() {
		given().queryParam("text", "b a B")
			.queryParam("n", 10)
		.when().get("/freqN")
		.then().statusCode(200)
			.body("word", contains("b", "a"))
			.body("frequency", contains(2, 1));
	}

	@Test
	void freqN_withoutNParameter_returnsEmptyList() {
		given().queryParam("text", TEXT)
		.when().get("/freqN")
		.then().statusCode(200)
			.body("$", empty());
	}

	@Test
	void freqN_withNegativeN_returnsEmptyList() {
		given().queryParam("text", TEXT)
			.queryParam("n", -1)
		.when().get("/freqN")
		.then().statusCode(200)
			.body("$", empty());
	}

	@Test
	void freqN_withNonNumericN_returnsNotFound() {
		// Jakarta REST answers 404 when a query parameter can't be converted to its Java type
		given().queryParam("text", TEXT)
			.queryParam("n", "abc")
		.when().get("/freqN")
		.then().statusCode(404);
	}

}
