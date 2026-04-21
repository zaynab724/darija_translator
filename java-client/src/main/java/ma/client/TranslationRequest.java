package ma.client;

import java.util.Objects;

/**
 * Client-side TranslationRequest — same pattern as professor's CreditCard in App.java client.
 */
public class TranslationRequest {
    private String text;
    private String sourceLang;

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

    @Override public int hashCode() { return Objects.hash(text, sourceLang); }
    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TranslationRequest o = (TranslationRequest) obj;
        return Objects.equals(text, o.text) && Objects.equals(sourceLang, o.sourceLang);
    }
}
