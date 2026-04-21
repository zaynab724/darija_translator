package ma.client;

import java.util.Objects;

/**
 * Client-side TranslationResponse — same pattern as professor's CreditCard return type in App.java.
 */
public class TranslationResponse {
    private String originalText;
    private String translatedText;
    private String sourceLang;
    private String targetLang;

    public TranslationResponse() {}
    public TranslationResponse(String originalText, String translatedText,
                               String sourceLang, String targetLang) {
        this.originalText   = originalText;
        this.translatedText = translatedText;
        this.sourceLang     = sourceLang;
        this.targetLang     = targetLang;
    }

    public String getOriginalText()   { return originalText; }
    public void setOriginalText(String v) { this.originalText = v; }
    public String getTranslatedText() { return translatedText; }
    public void setTranslatedText(String v) { this.translatedText = v; }
    public String getSourceLang()     { return sourceLang; }
    public void setSourceLang(String v) { this.sourceLang = v; }
    public String getTargetLang()     { return targetLang; }
    public void setTargetLang(String v) { this.targetLang = v; }

    @Override
    public String toString() {
        return "TranslationResponse [\n  originalText="   + originalText
                + "\n  translatedText=" + translatedText
                + "\n  sourceLang="     + sourceLang
                + "\n  targetLang="     + targetLang + "\n]";
    }

    @Override public int hashCode() {
        return Objects.hash(originalText, translatedText, sourceLang, targetLang);
    }
}
