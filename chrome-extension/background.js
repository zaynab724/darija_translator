/**
 * background.js — Service Worker for the Darija Translator Chrome Extension (Manifest V3)
 *
 * 1. Creates the right-click context menu entry (as required by project)
 * 2. Opens the side panel via chrome.sidePanel API
 * 3. Passes selected text to the side panel (auto-copy/paste requirement)
 */

chrome.runtime.onInstalled.addListener(() => {
    chrome.contextMenus.create({
        id: "translate-to-darija",
        title: "Translate to Darija",
        contexts: ["selection"]
    });
});

// Right-click → Translate to Darija
chrome.contextMenus.onClicked.addListener((info, tab) => {
    if (info.menuItemId === "translate-to-darija") {
        // Store the selected text so the side panel reads it (auto-paste requirement)
        chrome.storage.local.set({ pendingText: info.selectionText || "" }, () => {
            chrome.sidePanel.open({ tabId: tab.id });
        });
    }
});

// Extension icon click → open side panel
chrome.action.onClicked.addListener((tab) => {
    chrome.sidePanel.open({ tabId: tab.id });
});
