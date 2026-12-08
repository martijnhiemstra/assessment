# Word Frequency Analyzer

A small Java / Jakarta EE application that analyzes how often words appear in a piece of text. The analysis is available as a Java API (`WordFrequencyAnalyzer`) and as a set of REST endpoints running on Open Liberty.

> **About this project**
> I made this project as an assessment for **Sopra Steria**.
> Author: **Martijn Hiemstra**

---

## Features

The `WordFrequencyAnalyzer` interface provides three operations:

| Method | Description |
| --- | --- |
| `int calculateHighestFrequency(String text)` | Returns the highest frequency of any word in the text. |
| `int calculateFrequencyForWord(String text, String word)` | Returns how often a given word appears in the text. |
| `List<WordFrequency> calculateMostFrequentNWords(String text, int n)` | Returns the `n` most frequent words with their frequencies, highest frequency first. Words with the same frequency are sorted alphabetically. |

### What counts as a word

- A word is any sequence of letters `a-z` / `A-Z`. Everything else (spaces, punctuation, digits, accented letters) is a separator.
- Matching is **case-insensitive**: `The` and `the` count as the same word. Words are returned in lowercase.
- Example from the assignment: for `"The sun shines over the lake"` and `n = 3`, `calculateMostFrequentNWords` returns `("the", 2), ("lake", 1), ("over", 1)`.
- Because the definition is taken literally, some inputs give unusual results:
  - `don't` → `don` and `t`
  - `hello123world` → `hello` and `world`
  - `café` → `caf`

### Invalid input

The analyzer does not throw exceptions for invalid input:

- A `null` or empty text (or word) returns `0`.
- `calculateMostFrequentNWords` returns an empty list when the text is `null`/empty or when `n <= 0`.

---

## Tech stack

| | |
| --- | --- |
| Language | Java 25 |
| Platform | Jakarta EE 10 (Jakarta REST 3.1, JSON-B 3.0, CDI 4.0) |
| Application server | Open Liberty (started through the `liberty-maven-plugin`) |
| Build tool | Maven |
| Unit tests | JUnit 5 (Jupiter), run by Maven Surefire |
| Integration tests | REST Assured against a running Open Liberty server, run by Maven Failsafe |

## Project structure

```
src/
├── main/
│   ├── java/nl/martijnhiemstra/wordfrequency/
│   │   ├── application/RestApplication.java     # JAX-RS application, mounted on /api
│   │   ├── model/
│   │   │   ├── WordFrequency.java               # Word + frequency interface
│   │   │   ├── WordFrequencyImpl.java           # Immutable implementation
│   │   │   ├── WordFrequencyAnalyzer.java       # Analyzer interface
│   │   │   └── WordFrequencyAnalyzerImpl.java   # Analyzer implementation
│   │   ├── rest/WordRestController.java         # REST endpoints under /api/word
│   │   └── util/WordCountUtil.java              # Splits text into words and counts them
│   └── liberty/config/server.xml                # Open Liberty configuration (port 9080)
└── test/java/nl/martijnhiemstra/wordfrequency/
    ├── model/WordFrequencyAnalyzerImplTest.java # Unit tests for the analyzer
    ├── rest/WordRestControllerIT.java           # Integration tests for the REST endpoints
    └── util/WordCountUtilTest.java              # Unit tests for the word count utility
```

---

## Prerequisites

- **JDK 25** or newer (`java -version`)
- **Apache Maven 3.9+** (`mvn -v`)

You do not need to install an application server. The `liberty-maven-plugin` downloads Open Liberty the first time you start the app.

---

## Running the tests

The project has two kinds of tests:

| Kind | Classes | What they test | Command |
| --- | --- | --- | --- |
| Unit tests | `*Test` | The analyzer and the word count utility | `mvn test` |
| Integration tests | `*IT` | The REST endpoints on a running Open Liberty server: URL paths, parameter defaults, JSON output and HTTP status codes | `mvn verify` |

### Unit tests only

```bash
mvn test
```

This is fast and doesn't start a server.

### All tests, including the REST endpoints

```bash
mvn verify
```

This builds the WAR, runs the unit tests, starts Open Liberty, runs the integration tests against `http://localhost:9080/api/word`, and stops the server again. Port `9080` must be free, so stop any server you started yourself first.

To run the integration tests against a server on another port, pass `-Dhttp.port=<port>`.

### Single tests

Run a single unit test class:

```bash
mvn test -Dtest=WordFrequencyAnalyzerImplTest
```

Run a single test method:

```bash
mvn test -Dtest=WordCountUtilTest#test_calculateWordfrequenciesInText_withMultipleSameWords
```

Run a single integration test class:

```bash
mvn verify -Dtest=skip -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=WordRestControllerIT
```

Test reports are written to `target/surefire-reports/` (unit tests) and `target/failsafe-reports/` (integration tests).

---

## Starting the application

### Option 1: Dev mode (recommended during development)

```bash
mvn liberty:dev
```

This builds the application, starts Open Liberty, and deploys the app. Dev mode picks up code changes automatically, and you can press **Enter** in the terminal to run the unit and integration tests against the running server. Type `q` and press Enter to stop the server.

### Option 2: Run in the foreground

```bash
mvn package liberty:run
```

Stop the server with `Ctrl+C`.

### Option 3: Start in the background

```bash
mvn package liberty:start
# ... use the endpoints ...
mvn liberty:stop
```

Once the server reports `The defaultServer server is ready to run a smarter planet.`, the endpoints are available at:

```
http://localhost:9080/api/word/...
```

(HTTPS is configured on port `9443`.)

---

## REST endpoints

All endpoints use `GET`, take their input as query parameters, and return JSON. Remember to URL-encode the `text` parameter (for example, a space becomes `%20`).

### `GET /api/word/highest`

Returns the highest word frequency in the text.

| Parameter | Required | Description |
| --- | --- | --- |
| `text` | no (default `""`) | The text to analyze |

```bash
curl "http://localhost:9080/api/word/highest?text=hello%20world%20world%20world"
```

```json
3
```

### `GET /api/word/freq`

Returns how often a specific word appears in the text (case-insensitive).

| Parameter | Required | Description |
| --- | --- | --- |
| `text` | no (default `""`) | The text to analyze |
| `word` | no (default `""`) | The word to count |

```bash
curl "http://localhost:9080/api/word/freq?text=Hello%20world%20hello&word=hello"
```

```json
2
```

### `GET /api/word/freqN`

Returns the `n` most frequent words, sorted by frequency (highest first). Words with the same frequency are sorted alphabetically.

| Parameter | Required | Description |
| --- | --- | --- |
| `text` | no (default `""`) | The text to analyze |
| `n` | no (default `0`) | Number of words to return. `0` or a negative number returns an empty list. |

```bash
curl "http://localhost:9080/api/word/freqN?text=the%20sun%20shines%20over%20the%20lake&n=3"
```

```json
[
  { "frequency": 2, "word": "the" },
  { "frequency": 1, "word": "lake" },
  { "frequency": 1, "word": "over" }
]
```

`lake`, `over`, `shines` and `sun` all appear once. Because ties are sorted alphabetically, `lake` and `over` are returned.

> If `n` is not a number (for example `n=abc`), the server returns `404 Not Found`. This is the default behaviour of Jakarta REST when a query parameter can't be converted to its Java type.

You can also open these URLs directly in a browser.

---

## Building a WAR

```bash
mvn package
```

This produces `target/wordfrequency.war`, which you can deploy to any Jakarta EE 10 compatible server.

---

## Author

**Martijn Hiemstra**, created as an assessment for **Sopra Steria**.
