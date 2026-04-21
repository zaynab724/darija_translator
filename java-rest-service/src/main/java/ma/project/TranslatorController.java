package ma.project;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * TranslatorController — Spring Boot REST Controller for Darija translation.
 *
 * This is the Spring Boot equivalent of CreditCardResource.java from class.
 * The professor's slides show @RestController as the Spring way to handle HTTP requests.
 *
 * Mapping of professor's Jakarta REST → Spring Boot annotations:
 *   @Path          → @RequestMapping / @GetMapping / @PostMapping
 *   @GET           → @GetMapping
 *   @POST          → @PostMapping
 *   @PathParam     → @PathVariable
 *   @QueryParam    → @RequestParam
 *   @DefaultValue  → defaultValue in @RequestParam
 *   @Produces      → produces = MediaType.APPLICATION_JSON_VALUE
 *   @Consumes      → consumes = MediaType.APPLICATION_JSON_VALUE
 *   Response       → ResponseEntity<>
 *
 * Base URI: http://localhost:8080/darija-translator-rest-service/api/translator/
 */
@RestController
@RequestMapping("/api/translator")
@CrossOrigin(origins = "*")   // Allow Chrome extension and other clients (CORS)
public class TranslatorController {

    // Spring injects the GeminiService bean automatically (@Autowired)
    // Same concept as the professor using @EJB injection in the slides
    @Autowired
    private GeminiService geminiService;

    // -----------------------------------------------------------------------
    // METHOD 1: GET /api/translator/hello
    // Health check — same as HelloResource from class
    //
    // URI: GET http://localhost:8080/darija-translator-rest-service/api/translator/hello
    // -----------------------------------------------------------------------
    @GetMapping(value = "/hello", produces = MediaType.TEXT_PLAIN_VALUE)
    public String hello() {
        return "Darija Translator Service is running! "
                + "Use GET /translate?text=YourText or POST / with JSON body.";
    }

    // -----------------------------------------------------------------------
    // METHOD 2: GET /api/translator/translate?text=...&sourceLang=...
    // Translates via @RequestParam (equivalent to @QueryParam in class)
    // Returns plain text
    //
    // URI: GET http://localhost:8080/darija-translator-rest-service/api/translator/translate?text=Hello&sourceLang=English
    // -----------------------------------------------------------------------
    @GetMapping(value = "/translate", produces = MediaType.TEXT_PLAIN_VALUE)
    public String translateWithQueryParam(
            @RequestParam("text") String text,
            @RequestParam(value = "sourceLang", defaultValue = "English") String sourceLang) {

        if (text == null || text.isBlank()) {
            return "Error: 'text' parameter is required.";
        }
        return geminiService.translateToDarija(text, sourceLang);
    }

    // -----------------------------------------------------------------------
    // METHOD 3: GET /api/translator/translate/{text}
    // Translates via @PathVariable (equivalent to @PathParam in class)
    // Returns JSON (TranslationResponse)
    //
    // URI: GET http://localhost:8080/darija-translator-rest-service/api/translator/translate/Hello
    // -----------------------------------------------------------------------
    @GetMapping(
        value    = "/translate/{text}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public TranslationResponse translateWithPathVariable(@PathVariable("text") String text) {
        String sourceLang  = "English";
        String translated  = geminiService.translateToDarija(text, sourceLang);
        return new TranslationResponse(text, translated, sourceLang, "Moroccan Arabic Dialect - Darija");
    }

    // -----------------------------------------------------------------------
    // METHOD 4: POST /api/translator/
    // Translates via JSON request body (@RequestBody)
    // Equivalent to isValid(CreditCard cc) from class — Spring Boot's Jackson
    // automatically deserializes the JSON body into a TranslationRequest object
    // Returns JSON (TranslationResponse)
    //
    // URI: POST http://localhost:8080/darija-translator-rest-service/api/translator/
    // Body: { "text": "Hello", "sourceLang": "English" }
    // -----------------------------------------------------------------------
    @PostMapping(
        value    = "/",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public TranslationResponse translateWithBody(@RequestBody TranslationRequest request) {
        String sourceLang = (request.getSourceLang() != null) ? request.getSourceLang() : "English";
        String translated = geminiService.translateToDarija(request.getText(), sourceLang);
        return new TranslationResponse(
                request.getText(),
                translated,
                sourceLang,
                "Moroccan Arabic Dialect - Darija"
        );
    }

    // -----------------------------------------------------------------------
    // METHOD 5: POST /api/translator/create
    // Creates a translation and returns 201 Created with the URI
    // Equivalent to createCreditCard() from class that used Response.created(uri).build()
    // Spring Boot equivalent: ResponseEntity.created(uri).body(...)
    //
    // URI: POST http://localhost:8080/darija-translator-rest-service/api/translator/create
    // Body: { "text": "Hello", "sourceLang": "English" }
    // -----------------------------------------------------------------------
    @PostMapping(
        value    = "/create",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<TranslationResponse> createTranslation(@RequestBody TranslationRequest request) {

        String sourceLang = (request.getSourceLang() != null) ? request.getSourceLang() : "English";
        String translated = geminiService.translateToDarija(request.getText(), sourceLang);

        TranslationResponse response = new TranslationResponse(
                request.getText(),
                translated,
                sourceLang,
                "Moroccan Arabic Dialect - Darija"
        );

        // Build the URI of the created resource
        // Equivalent to uriInfo.getAbsolutePathBuilder().path(...).build() from class
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(request.getText().hashCode())
                .toUri();

        // Return 201 Created with Location header — same as Response.created(uri).build()
        return ResponseEntity.created(location).body(response);
    }

    // -----------------------------------------------------------------------
    // METHOD 6: GET /api/translator/info
    // Returns service metadata with custom headers
    // Equivalent to getInfo() from the slides: Response.status().header().entity().build()
    // Spring Boot equivalent: ResponseEntity with headers
    //
    // URI: GET http://localhost:8080/darija-translator-rest-service/api/translator/info
    // -----------------------------------------------------------------------
    @GetMapping(value = "/info", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TranslationResponse> getServiceInfo() {

        TranslationResponse info = new TranslationResponse(
                "Service Info",
                "N/A",
                "Any Language",
                "Moroccan Arabic Dialect - Darija"
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .header("X-Service-Name",  "DarijaTranslator")
                .header("X-LLM-Backend",   "Google Gemini 2.0 Flash Lite")
                .header("X-Model",         "gemini-2.0-flash-lite")
                .body(info);
    }
}
