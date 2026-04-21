package ma.project;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/**
 * TranslationResponse — model class returned by the REST service.
 *
 * Jackson automatically converts this to JSON in the HTTP response body.
 * Same concept as returning a CreditCard object from getCreditCard() in class —
 * Spring Boot's JacksonJsonHttpMessageConverter (shown in the professor's slides)
 * handles the Java → JSON conversion automatically.
 *
 * Example JSON response:
 * {
 *   "originalText": "Hello",
 *   "translatedText": "سلام",
 *   "sourceLang": "English",
 *   "targetLang": "Moroccan Arabic Dialect - Darija"
 * }
 */
public class TranslationResponse {

    @JsonProperty("originalText")
    private String originalText;

    @JsonProperty("translatedText")
    private String translatedText;

    @JsonProperty("sourceLang")
    private String sourceLang;

    @JsonProperty("targetLang")
    private String targetLang;

    // Default constructor — required for Jackson
    public TranslationResponse() {}

    public TranslationResponse(String originalText, String translatedText,
                               String sourceLang, String targetLang) {
        this.originalText   = originalText;
        this.translatedText = translatedText;
        this.sourceLang     = sourceLang;
        this.targetLang     = targetLang;
    }

    public String getOriginalText()   { return originalText; }
    public void setOriginalText(String originalText) { this.originalText = originalText; }

    public String getTranslatedText() { return translatedText; }
    public void setTranslatedText(String translatedText) { this.translatedText = translatedText; }

    public String getSourceLang()     { return sourceLang; }
    public void setSourceLang(String sourceLang) { this.sourceLang = sourceLang; }

    public String getTargetLang()     { return targetLang; }
    public void setTargetLang(String targetLang) { this.targetLang = targetLang; }

    @Override
    public String toString() {
        return "TranslationResponse [\n  originalText="   + originalText
                + "\n  translatedText=" + translatedText
                + "\n  sourceLang="     + sourceLang
                + "\n  targetLang="     + targetLang + "\n]";
    }

    @Override
    public int hashCode() {
        return Objects.hash(originalText, translatedText, sourceLang, targetLang);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TranslationResponse other = (TranslationResponse) obj;
        return Objects.equals(originalText,   other.originalText)
                && Objects.equals(translatedText, other.translatedText)
                && Objects.equals(sourceLang,     other.sourceLang)
                && Objects.equals(targetLang,     other.targetLang);
    }
}
