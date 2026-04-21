"""
Python Client for the Darija Translator Spring Boot REST Service.
Uses the `requests` library with Basic Authentication.

Install: pip install requests
Run:     python translator_client.py
         python translator_client.py --interactive
"""

import requests
import urllib.parse
import sys
from requests.auth import HTTPBasicAuth

BASE_URL = "http://localhost:8080/darija-translator-rest-service/api/translator"
AUTH     = HTTPBasicAuth("student", "darija123")


def translate_with_get(text: str, source_lang: str = "English") -> str:
    """GET /api/translator/translate?text=...&sourceLang=... → plain text"""
    try:
        r = requests.get(
            f"{BASE_URL}/translate",
            params={"text": text, "sourceLang": source_lang},
            headers={"Accept": "text/plain"},
            auth=AUTH, timeout=30
        )
        r.raise_for_status()
        return r.text
    except requests.exceptions.HTTPError as e:
        return f"HTTP Error {e.response.status_code}: {'Unauthorized' if e.response.status_code == 401 else str(e)}"
    except requests.exceptions.ConnectionError:
        return "Connection Error — is Spring Boot running on port 8080?"


def translate_with_post(text: str, source_lang: str = "English") -> dict | None:
    """POST /api/translator/ with JSON body → TranslationResponse dict"""
    try:
        r = requests.post(
            f"{BASE_URL}/",
            json={"text": text, "sourceLang": source_lang},
            headers={"Accept": "application/json"},
            auth=AUTH, timeout=30
        )
        r.raise_for_status()
        return r.json()
    except requests.exceptions.HTTPError as e:
        print(f"  HTTP Error: {e}")
        return None
    except requests.exceptions.ConnectionError:
        print("  Connection Error — is Spring Boot running on port 8080?")
        return None


def translate_with_path_param(text: str) -> dict | None:
    """GET /api/translator/translate/{text} → TranslationResponse dict"""
    try:
        r = requests.get(
            f"{BASE_URL}/translate/{urllib.parse.quote(text)}",
            headers={"Accept": "application/json"},
            auth=AUTH, timeout=30
        )
        r.raise_for_status()
        return r.json()
    except Exception as e:
        print(f"  Error: {e}")
        return None


def demo():
    print("=== Darija Translator Python Client ===\n")

    print("1. GET /translate?text=Hello&sourceLang=English")
    print(f"   Result: {translate_with_get('Hello, how are you?')}\n")

    print("2. POST / with JSON body")
    r = translate_with_post("I love Morocco")
    if r:
        print(f"   Original   : {r.get('originalText')}")
        print(f"   Translated : {r.get('translatedText')}")
        print(f"   {r.get('sourceLang')} → {r.get('targetLang')}\n")

    print("3. GET /translate/{text}")
    r = translate_with_path_param("Good morning")
    if r:
        print(f"   Original   : {r.get('originalText')}")
        print(f"   Translated : {r.get('translatedText')}\n")


def interactive_mode():
    print("\n=== Interactive Darija Translator ===")
    print("Type 'quit' to exit.\n")
    while True:
        text = input("Enter text to translate: ").strip()
        if text.lower() == "quit":
            print("Goodbye!")
            break
        if not text:
            continue
        lang   = input("Source language (default: English): ").strip() or "English"
        result = translate_with_post(text, lang)
        if result:
            print(f"\n  Darija: {result.get('translatedText')}\n")
        else:
            print("  Translation failed.\n")


if __name__ == "__main__":
    if len(sys.argv) > 1 and sys.argv[1] == "--interactive":
        interactive_mode()
    else:
        demo()
