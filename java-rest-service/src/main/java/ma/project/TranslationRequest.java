package ma.project;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/**
 * TranslationRequest — model class sent by the client to request a translation.
 *
 * Spring Boot uses Jackson to automatically marshal/unmarshal this to/from JSON
 * (same concept as @XmlRootElement + JAXB from the professor's CreditCard class,
 * but Spring Boot handles it automatically with no extra configuration).
 *
 * Example JSON body:
 * {
 *   "text": "Hello, how are you?",
 *   "sourceLang": "English"
 * }
 */
public class TranslationRequest {

    @JsonProperty("text")
    private String text;          // The text to translate

    @JsonProperty("sourceLang")
    private String sourceLang;    // e.g. "English", "French", "Spanish"

    // Default constructor — required for Jackson deserialization
    public TranslationRequest() {}

    public TranslationRequest(String text, String sourceLang) {
        this.text = text;
        this.sourceLang = sourceLang;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getSourceLang() { return sourceLang; }
    public void setSourceLang(String sourceLang) { this.sourceLang = sourceLang; }

    @Override
    public String toString() {
        return "TranslationRequest [text=" + text + ", sourceLang=" + sourceLang + "]";
    }

    @Override
    public int hashCode() { return Objects.hash(text, sourceLang); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TranslationRequest other = (TranslationRequest) obj;
        return Objects.equals(text, other.text)
                && Objects.equals(sourceLang, other.sourceLang);
    }
}
