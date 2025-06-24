package com.technonext.map_service.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Utility class for processing address components from geocoding response.
 * Cleans and formats addresses for consistency and readability.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AddressProcessor {
    private static final int MATCHING_THRESHOLD = 45; // Similarity percentage threshold to detect duplicates
    private final ObjectMapper objectMapper;


    /**
     * EXACT replica of Android processAddress() method
     * Input: List of formatted address strings (like Android's List<Address>)
     * Output: Clean formatted address (English-only)
     */
    public String processAddress(List<String> addresses) {
        List<String> addressPartsList = new ArrayList<>();

        for (String addressLine : addresses) {
            if (addressLine != null && !addressLine.isEmpty()) {
                String[] parts = addressLine.split(",");
                String partOfAddress = parts[0].trim(); // First part

                // If part is just a number (e.g., house number), move to next part
                if (isInteger(partOfAddress)) {
                    partOfAddress = parts.length > 1 ? parts[1].trim() : partOfAddress;
                }

                // Clean up administrative region labels (English only)
                if (partOfAddress.contains("Upazila") ||
                        partOfAddress.contains("District") ||
                        partOfAddress.contains("Division")) {

                    log.debug("AddressB: {}", partOfAddress);
                    String[] splitPart = partOfAddress.split(" ");
                    if (splitPart.length > 2) {
                        // Kotlin: splitPart.dropLast(1).joinToString(" ")
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < splitPart.length - 1; i++) {
                            sb.append(splitPart[i]);
                            if (i < splitPart.length - 2) sb.append(" ");
                        }
                        partOfAddress = sb.toString();
                    } else if (splitPart.length > 0) {
                        partOfAddress = splitPart[0];
                    }
                    log.debug("AddressA: {}", partOfAddress);
                }

                // Only process English text - skip Bengali/non-Latin characters
                if (isEnglishText(partOfAddress)) {
                    // Validate and add part if eligible
                    boolean checkResult = checkAddressPart(partOfAddress, addressPartsList);
                    if (checkResult) {
                        addressPartsList.add(partOfAddress);
                    }
                } else {
                    log.debug("Skipping non-English text: {}", partOfAddress);
                }
            }
        }

        // Join final address string - Kotlin: addressPartsList.joinToString(",")
        String addressText = String.join(",", addressPartsList);

        // Add prefix if first word is a number (e.g., "123" -> "House no# 123")
        boolean isHouseNumber = false;
        if (!addressPartsList.isEmpty()) {
            String firstPart = addressPartsList.getFirst();
            String[] firstWords = firstPart.split(" ");
            if (firstWords.length > 0 && isInteger(firstWords[0])) {
                isHouseNumber = true;
            }
        }
        addressText = isHouseNumber ? "House no# " + addressText : addressText;

        log.debug("Final address: {}", addressText);
        return addressText.isEmpty() ? "Address not found" : addressText;
    }

    /**
     * Check if text contains only English/Latin characters
     * Allows: letters, numbers, spaces, common punctuation
     */
    private boolean isEnglishText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }

        // Check if string contains only Latin characters, numbers, spaces, and common punctuation
        return text.matches("^[a-zA-Z0-9\\s.,\\-#()&/]+$");
    }

    /**
     * EXACT replica of Android checkAddressPart() method
     * Simplified for English-only processing
     */
    private boolean checkAddressPart(String partOfAddress, List<String> partsOfAddress) {
        List<String> roadKeywords = Arrays.asList(" Rd", "RD", "RD no", "Road NO",
                "Road Number", "RD number", "Road", "ave", "ln", "section", "Street", "St");

        if (partOfAddress.contains("+") || partOfAddress.contains("Unnamed")) return false;
        if (isInteger(partOfAddress)) return false;

        // Skip common country name
        if (partOfAddress.equalsIgnoreCase("Bangladesh")) return false;

        // Check for road keywords
        boolean containsRoadKeyword = roadKeywords.stream()
                .anyMatch(keyword -> partOfAddress.toLowerCase().contains(keyword.toLowerCase()));

        if (containsRoadKeyword) {
            // Avoid duplicate road keywords
            boolean hasDuplicateRoadKeyword = partsOfAddress.stream()
                    .anyMatch(existingPart ->
                            roadKeywords.stream().anyMatch(keyword ->
                                    existingPart.toLowerCase().contains(keyword.toLowerCase())));
            if (hasDuplicateRoadKeyword) {
                return false;
            }
        }

        // Avoid similarity-based duplicates
        boolean hasSimilarPart = partsOfAddress.stream()
                .anyMatch(otherPart -> similarityCheck(partOfAddress, otherPart));

        return !hasSimilarPart;
    }

    /**
     * EXACT replica of Android similarityCheck() method
     */
    private boolean similarityCheck(String lhs, String rhs) {
        int maxLen = Math.max(lhs.length(), rhs.length());
        if (maxLen == 0) return false;

        int distance = calculateSimilarity(lhs, rhs);
        double percentage = (1.0 - (double) distance / maxLen) * 100;
        log.debug("similarityPercentage: {} , {} = {}", lhs, rhs, percentage);

        if (percentage > MATCHING_THRESHOLD) {
            if (isMultiWord(lhs) && isMultiWord(rhs)) {
                log.debug("similarityPercentage: 1word");
                return lhs.equals(rhs); // Multi-word strings must be exact
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    /**
     * EXACT replica of Android calculateSimilarity() method (Levenshtein distance)
     */
    private int calculateSimilarity(String lhs, String rhs) {
        int lhsLength = lhs.length();
        int rhsLength = rhs.length();
        int[][] distanceMatrix = new int[lhsLength + 1][rhsLength + 1];

        for (int i = 0; i <= lhsLength; i++) distanceMatrix[i][0] = i;
        for (int j = 0; j <= rhsLength; j++) distanceMatrix[0][j] = j;

        for (int i = 1; i <= lhsLength; i++) {
            for (int j = 1; j <= rhsLength; j++) {
                int cost = lhs.charAt(i - 1) == rhs.charAt(j - 1) ? 0 : 1;
                distanceMatrix[i][j] = Math.min(
                        Math.min(
                                distanceMatrix[i - 1][j] + 1,      // deletion
                                distanceMatrix[i][j - 1] + 1       // insertion
                        ),
                        distanceMatrix[i - 1][j - 1] + cost        // substitution
                );
            }
        }

        return distanceMatrix[lhsLength][rhsLength];
    }

    /**
     * EXACT replica of Android isInteger() extension
     */
    private boolean isInteger(String str) {
        try {
            Integer.parseInt(str.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * EXACT replica of Android isOneWord() extension
     * Note: Android method name is confusing - it returns true for MULTI-word strings
     */
    private boolean isMultiWord(String str) {
        String[] words = str.trim().split("\\s+");
        log.debug("similarityPercentage: {} {}", str, words.length);
        return words.length > 1; // Android's isOneWord() actually checks for multi-word
    }
}