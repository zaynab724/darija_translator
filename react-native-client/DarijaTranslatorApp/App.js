/**
 * App.js — Main screen for the Darija Translator React Native App
 *
 * Features:
 *   - Source language selector (chip buttons)
 *   - Text input
 *   - Calls Spring Boot REST service via POST (api.js)
 *   - Displays Darija result in RTL
 *   - Clean mobile UI
 *
 * Run with Expo:
 *   npx expo start
 *   Press 'a' for Android emulator, 'i' for iOS simulator
 */

import React, { useState } from "react";
import {
    StyleSheet,
    Text,
    TextInput,
    View,
    TouchableOpacity,
    ScrollView,
    ActivityIndicator,
    Alert,
    Platform,
    StatusBar,
    Clipboard
} from "react-native";
import { translateText } from "./api";

const LANGUAGES = ["English", "French", "Spanish", "Arabic (MSA)"];

const GREEN_DARK  = "#2c6e49";
const GREEN_LIGHT = "#52b788";
const BG          = "#f4f6f9";

export default function App() {

    const [inputText,    setInputText]    = useState("");
    const [sourceLang,   setSourceLang]   = useState("English");
    const [translation,  setTranslation]  = useState(null);
    const [isLoading,    setIsLoading]    = useState(false);
    const [errorMessage, setErrorMessage] = useState("");
    const [copied,       setCopied]       = useState(false);

    // ------------------------------------------------------------------
    // handleTranslate — calls POST /api/translator/ via api.js
    // ------------------------------------------------------------------
    const handleTranslate = async () => {
        if (!inputText.trim()) {
            Alert.alert("Input Required", "Please enter text to translate.");
            return;
        }

        setIsLoading(true);
        setErrorMessage("");
        setTranslation(null);

        try {
            // translateText() calls TranslatorController.translateWithBody()
            // Spring Boot returns a TranslationResponse JSON object
            const result = await translateText(inputText.trim(), sourceLang);
            setTranslation(result);
        } catch (error) {
            setErrorMessage(error.message || "An unexpected error occurred.");
        } finally {
            setIsLoading(false);
        }
    };

    const handleClear = () => {
        setInputText("");
        setTranslation(null);
        setErrorMessage("");
        setCopied(false);
    };

    const handleCopy = () => {
        if (translation?.translatedText) {
            Clipboard.setString(translation.translatedText);
            setCopied(true);
            setTimeout(() => setCopied(false), 2000);
        }
    };

    return (
        <View style={styles.container}>
            <StatusBar barStyle="light-content" backgroundColor={GREEN_DARK} />

            {/* ── Header ── */}
            <View style={styles.header}>
                <Text style={styles.headerTitle}>🇲🇦 Darija Translator</Text>
                <Text style={styles.headerSub}>
                    Spring Boot + Gemini 3 Flash
                </Text>
            </View>

            <ScrollView style={styles.body} keyboardShouldPersistTaps="handled">

                {/* ── Language chips ── */}
                <View style={styles.card}>
                    <Text style={styles.label}>Source Language</Text>
                    <ScrollView horizontal showsHorizontalScrollIndicator={false}>
                        {LANGUAGES.map(lang => (
                            <TouchableOpacity
                                key={lang}
                                style={[styles.chip, sourceLang === lang && styles.chipActive]}
                                onPress={() => setSourceLang(lang)}
                            >
                                <Text style={[
                                    styles.chipText,
                                    sourceLang === lang && styles.chipTextActive
                                ]}>
                                    {lang}
                                </Text>
                            </TouchableOpacity>
                        ))}
                    </ScrollView>
                </View>

                {/* ── Text input ── */}
                <View style={styles.card}>
                    <Text style={styles.label}>Text to Translate</Text>
                    <TextInput
                        style={styles.textInput}
                        multiline
                        numberOfLines={4}
                        placeholder={`Enter ${sourceLang} text here...`}
                        placeholderTextColor="#aaa"
                        value={inputText}
                        onChangeText={setInputText}
                        textAlignVertical="top"
                    />
                </View>

                {/* ── Buttons ── */}
                <View style={styles.btnRow}>
                    <TouchableOpacity
                        style={[styles.btn, styles.btnTranslate, isLoading && styles.btnDisabled]}
                        onPress={handleTranslate}
                        disabled={isLoading}
                    >
                        {isLoading
                            ? <ActivityIndicator color="white" />
                            : <Text style={styles.btnText}>Translate to Darija</Text>
                        }
                    </TouchableOpacity>

                    <TouchableOpacity
                        style={[styles.btn, styles.btnClear]}
                        onPress={handleClear}
                    >
                        <Text style={[styles.btnText, { color: GREEN_DARK }]}>Clear</Text>
                    </TouchableOpacity>
                </View>

                {/* ── Error ── */}
                {errorMessage !== "" && (
                    <View style={styles.errorBox}>
                        <Text style={styles.errorText}>⚠️ {errorMessage}</Text>
                        <Text style={styles.errorHint}>
                            Make sure Spring Boot is running on port 8080.
                        </Text>
                    </View>
                )}

                {/* ── Result ── */}
                {translation && (
                    <View style={styles.card}>
                        <Text style={styles.label}>Translation (Darija)</Text>

                        {/* RTL text box for Darija */}
                        <View style={styles.resultBox}>
                            <Text style={styles.resultText}>
                                {translation.translatedText}
                            </Text>
                        </View>

                        {/* Source → Target label */}
                        <Text style={styles.metaText}>
                            {translation.sourceLang} → {translation.targetLang}
                        </Text>

                        {/* Copy button */}
                        <TouchableOpacity
                            style={styles.copyBtn}
                            onPress={handleCopy}
                        >
                            <Text style={styles.copyBtnText}>
                                {copied ? "✅ Copied!" : "📋 Copy Translation"}
                            </Text>
                        </TouchableOpacity>
                    </View>
                )}

                <View style={{ height: 40 }} />
            </ScrollView>
        </View>
    );
}

const styles = StyleSheet.create({
    container: {
        flex: 1,
        backgroundColor: BG
    },

    /* Header */
    header: {
        backgroundColor: GREEN_DARK,
        paddingTop:       Platform.OS === "ios" ? 54 : 32,
        paddingBottom:    18,
        paddingHorizontal: 20,
        alignItems:       "center"
    },
    headerTitle: {
        color:      "white",
        fontSize:   22,
        fontWeight: "bold"
    },
    headerSub: {
        color:     "rgba(255,255,255,0.8)",
        fontSize:  12,
        marginTop: 4
    },

    /* Scrollable body */
    body: {
        flex:    1,
        padding: 16
    },

    /* Cards */
    card: {
        backgroundColor: "white",
        borderRadius:    10,
        padding:         14,
        marginBottom:    12,
        shadowColor:     "#000",
        shadowOffset:    { width: 0, height: 2 },
        shadowOpacity:   0.07,
        shadowRadius:    4,
        elevation:       2
    },
    label: {
        fontSize:      11,
        fontWeight:    "700",
        color:         "#666",
        textTransform: "uppercase",
        letterSpacing: 0.5,
        marginBottom:  8
    },

    /* Language chips */
    chip: {
        paddingHorizontal: 14,
        paddingVertical:   7,
        borderRadius:      20,
        borderWidth:       1,
        borderColor:       "#ddd",
        marginRight:       8,
        backgroundColor:   "white"
    },
    chipActive: {
        backgroundColor: GREEN_DARK,
        borderColor:     GREEN_DARK
    },
    chipText: {
        fontSize: 13,
        color:    "#555"
    },
    chipTextActive: {
        color:      "white",
        fontWeight: "600"
    },

    /* Text input */
    textInput: {
        borderWidth:   1,
        borderColor:   "#ddd",
        borderRadius:  8,
        padding:       10,
        fontSize:      15,
        minHeight:     100,
        color:         "#333"
    },

    /* Buttons */
    btnRow: {
        flexDirection: "row",
        gap:           10,
        marginBottom:  12
    },
    btn: {
        flex:            1,
        padding:         13,
        borderRadius:    8,
        alignItems:      "center",
        justifyContent:  "center"
    },
    btnTranslate: {
        backgroundColor: GREEN_DARK
    },
    btnClear: {
        backgroundColor: "white",
        borderWidth:     1,
        borderColor:     GREEN_DARK
    },
    btnDisabled: {
        backgroundColor: "#aaa"
    },
    btnText: {
        color:      "white",
        fontWeight: "700",
        fontSize:   15
    },

    /* Error box */
    errorBox: {
        backgroundColor: "#fdecea",
        borderRadius:    8,
        padding:         12,
        marginBottom:    12,
        borderLeftWidth: 4,
        borderLeftColor: "#e53e3e"
    },
    errorText: {
        color:    "#c0392b",
        fontSize: 13,
        fontWeight: "600"
    },
    errorHint: {
        color:     "#999",
        fontSize:  11,
        marginTop: 4
    },

    /* Result */
    resultBox: {
        backgroundColor: "#f0faf4",
        borderRadius:    8,
        padding:         12,
        borderWidth:     1,
        borderColor:     "#b7e4c7",
        marginBottom:    8
    },
    resultText: {
        fontSize:         18,
        color:            "#1b4332",
        textAlign:        "right",   // RTL for Darija
        writingDirection: "rtl",
        lineHeight:       28,
        fontWeight:       "500"
    },
    metaText: {
        fontSize:  11,
        color:     "#888",
        textAlign: "center",
        marginBottom: 10
    },
    copyBtn: {
        backgroundColor: "#eee",
        borderRadius:    6,
        padding:         8,
        alignItems:      "center"
    },
    copyBtnText: {
        fontSize: 13,
        color:    "#333"
    }
});
