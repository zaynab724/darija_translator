# 🇲🇦 Darija Translator --- LLM-Powered RESTful Web Service

**Mini Project 2 \| Advanced Distributed Programming Paradigms**\
**Professor:** Pr. El Habib Nfaoui

------------------------------------------------------------------------

## Overview

A robust Spring Boot RESTful Web Service designed to translate text from
multiple source languages (English, French, Spanish, and Arabic MSA)
into Moroccan Arabic Dialect (Darija).

The system leverages the **Google Gemini 3 Flash model** for
high-accuracy, context-aware translations.

------------------------------------------------------------------------

## Why Spring Boot?

To align with modern distributed paradigms, Spring Boot was utilized to
replace traditional Jakarta EE boilerplate:

-   **Embedded Tomcat:** No manual WildFly or GlassFish setup\
-   **Java-Based Security:** Replaced web.xml with a fluent
    SecurityFilterChain\
-   **Simplified Configuration:** Credentials and API keys managed in
    `application.properties`\
-   **Jakarta Mapping:** REST concepts follow course slide patterns

------------------------------------------------------------------------

## Project Structure

    darija-translator/
    │
    ├── java-rest-service/              
    │   ├── src/main/java/ma/project/
    │   │   ├── DarijaTranslatorApplication.java
    │   │   ├── TranslatorController.java
    │   │   ├── GeminiService.java
    │   │   └── SecurityConfig.java
    │   └── resources/application.properties
    │
    ├── chrome-extension/               
    │   ├── sidepanel.html/js
    │   └── manifest.json
    │
    ├── php-client/                     
    │   └── translator_client.php
    │
    ├── python-client/                  
    │   └── translator_client.py
    │
    └── react-native-client/            
        └── DarijaTranslatorApp/
            ├── App.js
            └── api.js

------------------------------------------------------------------------

## Quick Start

### 1. Configure the Backend

-   Obtain a Gemini API Key from Google AI Studio\

-   Open:

        java-rest-service/src/main/resources/application.properties

-   Add your key:

        gemini.api.key=YOUR_ACTUAL_KEY

### 2. Launch the Service

``` bash
cd java-rest-service
mvn spring-boot:run
```

Server runs at:\
👉 http://localhost:8080/darija-translator-rest-service

------------------------------------------------------------------------

## Testing the Endpoints

### Basic Authentication

  Username   Password    Role
  ---------- ----------- ------------
  student    darija123   TRANSLATOR

------------------------------------------------------------------------

### Example Requests

#### POST (JSON Body)

``` bash
curl -u student:darija123 \
-X POST -H "Content-Type: application/json" \
-d '{"text":"Physics is the study of matter","sourceLang":"English"}' \
"http://localhost:8080/darija-translator-rest-service/api/translator/"
```

#### GET (Path Variable)

``` bash
curl -u student:darija123 \
"http://localhost:8080/darija-translator-rest-service/api/translator/translate/Bonjour"
```

------------------------------------------------------------------------

## Client Platforms

### React Native Mobile App

-   Cross-platform interface for mobile translation\
-   Run:

``` bash
npx expo start
```

-   Press **w** to preview in browser

------------------------------------------------------------------------

### Chrome Extension

-   Translate selected text directly in browser\
-   Works via context menu + side panel

------------------------------------------------------------------------

### Python & PHP Clients

-   Demonstrates interoperability\
-   Uses:
    -   Python `requests`
    -   PHP `cURL`

------------------------------------------------------------------------

## LLM Integration

-   **Model:** Gemini 3 Flash\
-   High-speed, context-aware translations\
-   Optimized for Moroccan Darija nuances\
-   Integrated via REST calls in `GeminiService`

------------------------------------------------------------------------

## Author

**Zaynab Aboulkacem**

**Advanced Distributed Programming Paradigms (2025--2026)**
