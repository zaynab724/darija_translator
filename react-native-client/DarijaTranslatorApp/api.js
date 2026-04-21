/**
 * api.js — API service for the Darija Translator React Native app
 *
 * Calls the Spring Boot REST service (TranslatorController).
 * Uses Basic Authentication — same credentials as all other clients.
 * Uses fetch() — React Native's built-in HTTP client.
 *
 * URL notes:
 *   Android emulator → 10.0.2.2 maps to your PC's localhost
 *   iOS simulator    → use localhost directly
 *   Physical device  → use your PC's LAN IP (e.g. 192.168.1.100)
 */

const BASE_URL =
    "http://10.126.171.16:8080/darija-translator-rest-service/api/translator";
//   ↑ Change to "http://localhost:8080/..." for iOS simulator
//   ↑ Change to "http://192.168.x.x:8080/..." for a real device

const USERNAME = "student";
const PASSWORD = "darija123";

/** Build the Basic Auth header value */
function getAuthHeader() {
    // btoa() is available in React Native's JS engine
    return "Basic " + btoa(`${USERNAME}:${PASSWORD}`);
}

/**
 * POST /api/translator/ with JSON body.
 * Calls TranslatorController.translateWithBody() on the server.
 *
 * Same concept as the professor's isValid(CreditCard) from App.java —
 * the object is serialized to JSON and sent in the request body.
 *
 * @param {string} text       Text to translate
 * @param {string} sourceLang Source language (default: "English")
 * @returns {Promise<Object>} TranslationResponse JSON object
 */
export async function translateText(text, sourceLang = "English") {
    const response = await fetch(`${BASE_URL}/`, {
        method: "POST",
        headers: {
            "Content-Type":  "application/json",
            "Accept":        "application/json",
            "Authorization": getAuthHeader()
        },
        body: JSON.stringify({ text, sourceLang })
    });

    if (response.status === 401) {
        throw new Error("Authentication failed. Check username and password.");
    }
    if (!response.ok) {
        throw new Error(`Server error: ${response.status}`);
    }

    return await response.json();  // Returns TranslationResponse object
}

/**
 * GET /api/translator/translate?text=...&sourceLang=...
 * Calls TranslatorController.translateWithQueryParam() — plain text response.
 *
 * Same concept as the professor's validate() with @PathParam from CreditCardResource.
 *
 * @param {string} text       Text to translate
 * @param {string} sourceLang Source language
 * @returns {Promise<string>} Plain text Darija translation
 */
export async function translateTextGet(text, sourceLang = "English") {
    const url =
        `${BASE_URL}/translate?text=${encodeURIComponent(text)}&sourceLang=${encodeURIComponent(sourceLang)}`;

    const response = await fetch(url, {
        method: "GET",
        headers: {
            "Accept":        "text/plain",
            "Authorization": getAuthHeader()
        }
    });

    if (!response.ok) {
        throw new Error(`Server error: ${response.status}`);
    }

    return await response.text();
}
