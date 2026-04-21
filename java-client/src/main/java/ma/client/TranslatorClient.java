package ma.client;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;

/**
 * TranslatorClient — Java client for the Darija Translator REST service.
 *
 * Follows the EXACT same structure as the professor's App.java:
 *
 *   Professor's App.java              →  This client
 *   ─────────────────────────────────────────────────────────
 *   isValid() raw JSON                →  translateWithRawJson()
 *   isValid(CreditCard creditCard)    →  translateWithObject(TranslationRequest)
 *   getCreditCard(Long creditCardId)  →  getTranslationResponse(String text)
 *
 * Instead of ClientBuilder (Jakarta REST Client API), we use Spring's RestTemplate
 * which is the Spring Boot equivalent for making HTTP client calls.
 * The professor's slides mention Spring Boot's HTTP client support.
 */
public class TranslatorClient {

    // Credentials — must match application.properties on the server
    private static final String USERNAME = "student";
    private static final String PASSWORD = "darija123";

    private static final String BASE_URL =
            "http://localhost:8080/darija-translator-rest-service/api/translator";

    // RestTemplate — Spring Boot's HTTP client (equivalent to ClientBuilder.newClient())
    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {

        TranslatorClient client = new TranslatorClient();

        System.out.println("=== Darija Translator Java Client ===\n");

        // 1. GET with query param — same as professor's first call in App.java
        System.out.println("1. Call translate() with GET + @RequestParam:");
        System.out.println("   " + client.translateWithGet("Hello, how are you?", "English"));
        System.out.println();

        // 2. GET with path variable — same as getCreditCard(Long) pattern
        System.out.println("2. Call translate() with GET + @PathVariable:");
        System.out.println("   " + client.translateWithPathVariable("Good morning"));
        System.out.println();

        // 3. POST with raw JSON string — same as isValid() raw JSON in professor's App.java
        System.out.println("3. Call translate() POST with raw JSON string:");
        System.out.println("   " + client.translateWithRawJson());
        System.out.println();

        // 4. POST with Java object (Spring/Jackson handles Java → JSON automatically)
        //    Same as isValid(CreditCard creditCard) in professor's App.java
        TranslationRequest request = new TranslationRequest("I love Morocco", "English");
        System.out.println("4. Call translate() POST with Java object (Jackson handles JSON conversion):");
        System.out.println("   " + client.translateWithObject(request));
        System.out.println();

        // 5. GET full response object — same as getCreditCard() returning CreditCard object
        System.out.println("5. Call translateByPath() and get full TranslationResponse object:");
        System.out.println("   " + client.getTranslationResponse("Thank you very much"));
    }

    /**
     * Builds the Authorization header for Basic Auth.
     * Same concept as the base64 encoding shown in the Jakarta client —
     * Authorization: Basic base64(username:password)
     */
    private HttpHeaders buildAuthHeaders() {
        String credentials = Base64.getEncoder()
                .encodeToString((USERNAME + ":" + PASSWORD).getBytes());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Basic " + credentials);
        return headers;
    }

    /**
     * GET /api/translator/translate?text=...&sourceLang=...
     * Returns plain text.
     * Equivalent to: client.target(url).queryParam(...).request(TEXT_PLAIN).get(String.class)
     */
    public String translateWithGet(String text, String sourceLang) {
        String url = BASE_URL + "/translate?text={text}&sourceLang={sourceLang}";

        HttpHeaders headers = buildAuthHeaders();
        headers.setAccept(java.util.List.of(MediaType.TEXT_PLAIN));
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class, text, sourceLang);

        return response.getBody();
    }

    /**
     * GET /api/translator/translate/{text}
     * Returns plain text.
     * Equivalent to: client.target(url + "/44").request(APPLICATION_JSON).get(CreditCard.class)
     */
    public String translateWithPathVariable(String text) {
        String url = BASE_URL + "/translate/{text}";

        HttpHeaders headers = buildAuthHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class, text);

        return response.getBody();
    }

    /**
     * POST /api/translator/ with raw JSON string.
     *
     * When using non-Java clients (curl, PHP, Python), raw JSON is sent.
     * This shows the same thing works from Java too.
     * Same pattern and comment as professor's isValid() method.
     */
    public String translateWithRawJson() {
        String url = BASE_URL + "/";

        // Raw JSON string — same as professor's App.java isValid() method
        String rawJson = """
                {
                    "text": "What is your name?",
                    "sourceLang": "English"
                }
                """;

        HttpHeaders headers = buildAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<>(rawJson, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, String.class);

        return response.getBody();
    }

    /**
     * POST /api/translator/ with a Java TranslationRequest object.
     *
     * Spring's RestTemplate + Jackson automatically converts Java → JSON.
     * Same as professor's isValid(CreditCard creditCard) — seamless Java to JSON conversion.
     */
    public String translateWithObject(TranslationRequest request) {
        String url = BASE_URL + "/";

        HttpHeaders headers = buildAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<TranslationRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, String.class);

        return response.getBody();
    }

    /**
     * GET /api/translator/translate/{text} mapped to TranslationResponse object.
     * Same as professor's getCreditCard(Long) → returns CreditCard object directly.
     */
    public TranslationResponse getTranslationResponse(String text) {
        String url = BASE_URL + "/translate/{text}";

        HttpHeaders headers = buildAuthHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<TranslationResponse> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, TranslationResponse.class, text);

        return response.getBody();
    }
}
