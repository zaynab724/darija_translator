/**
 * sidepanel.js — Updated for GET method & Plain Text response
 */

// Matches your Spring Boot context path exactly
const BASE_URL = "http://localhost:8080/darija-translator-rest-service/api/translator/";

const translateBtn = document.getElementById("translateBtn");
const inputText    = document.getElementById("inputText");
const resultBox    = document.getElementById("result-box");
const resultCard   = document.getElementById("result-card");
const statusEl     = document.getElementById("status");
const copyBtn      = document.getElementById("copyBtn");
const usernameEl   = document.getElementById("username");
const passwordEl   = document.getElementById("password");

// Auto-paste selected text from right-click
document.addEventListener("DOMContentLoaded", () => {
    chrome.storage.local.get("pendingText", (data) => {
        if (data.pendingText) {
            inputText.value = data.pendingText;
            chrome.storage.local.remove("pendingText");
            // Auto-trigger translation for the context menu flow
            translateBtn.click();
        }
    });
});

translateBtn.addEventListener("click", async () => {
    const text = inputText.value.trim();
    const user = usernameEl.value.trim();
    const pass = passwordEl.value.trim();

    if (!text) {
        setStatus("Please enter text to translate.", "error");
        return;
    }

    setStatus("Translating...", "loading");
    translateBtn.disabled = true;
    resultCard.style.display = "none";

    try {
        const credentials = btoa(user + ":" + pass);

        // We use the GET endpoint that we verified earlier with curl
        const url = `${BASE_URL}translate?text=${encodeURIComponent(text)}`;

        const response = await fetch(url, {
            method: "GET",
            headers: {
                "Authorization": "Basic " + credentials
            }
        });

        if (response.status === 401) {
            setStatus("Authentication failed. Check credentials.", "error");
            return;
        }

        if (!response.ok) {
            setStatus("Server error: " + response.status, "error");
            return;
        }

        // The Java backend returns the translation as a simple string (text/plain)
        const translation = await response.text();

        resultBox.textContent = translation;
        resultCard.style.display = "block";
        setStatus("Translation complete.", "");

    } catch (err) {
        setStatus("Connection error — is Spring Boot running?", "error");
        console.error(err);
    } finally {
        translateBtn.disabled = false;
    }
});

copyBtn.addEventListener("click", () => {
    const text = resultBox.textContent;
    if (text) {
        navigator.clipboard.writeText(text).then(() => {
            copyBtn.textContent = "Copied!";
            setTimeout(() => { copyBtn.textContent = "📋 Copy Translation"; }, 2000);
        });
    }
});

function setStatus(msg, type) {
    statusEl.textContent = msg;
    statusEl.className = type || "";
}