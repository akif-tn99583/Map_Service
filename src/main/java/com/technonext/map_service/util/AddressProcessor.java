package com.technonext.map_service.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
     * Process an ApiResponse containing geocoding results to extract a clean address.
     *
     * @param apiResponseJson The response from geocoding service
     * @return A formatted address string
     */
    public String processGeocodingResponse(String apiResponseJson) {
        log.debug("Processing geocoding response: {}", apiResponseJson);

        try {
            JsonNode rootNode = objectMapper.readTree(apiResponseJson);
            JsonNode resultsNode = rootNode.path("data").path("results");

            if (resultsNode.isArray() && !resultsNode.isEmpty()) {
                List<String> addressCandidates = new ArrayList<>();

                // Extract address candidates from each result
                for (JsonNode result : resultsNode) {
                    String formattedAddress = result.path("formattedAddress").asText("");
                    if (!formattedAddress.isEmpty()) {
                        addressCandidates.add(formattedAddress);
                    }

                    // Extract address components if available
                    JsonNode components = result.path("addressComponents");
                    if (components.isArray() && !components.isEmpty()) {
                        for (JsonNode component : components) {
                            if (component.has("types") && component.path("types").isArray()) {
                                for (JsonNode type : component.path("types")) {
                                    String typeStr = type.asText();
                                    if (typeStr.equals("route") || typeStr.equals("street_number")) {
                                        String longName = component.path("longName").asText("");
                                        if (!longName.isEmpty()) {
                                            addressCandidates.add(longName);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                return processAddress(addressCandidates);
            }

            log.warn("No geocoding results found in response");
            return "Address not found";

        } catch (Exception e) {
            log.error("Error processing geocoding response: {}", e.getMessage());
            return "Error processing address";
        }
    }

    /**
     * Process geocoding results asynchronously
     *
     * @param apiResponseJson The response from geocoding service
     * @return CompletableFuture with processed address
     */
    public CompletableFuture<String> processGeocodingResponseAsync(String apiResponseJson) {
        return CompletableFuture.supplyAsync(() -> processGeocodingResponse(apiResponseJson));
    }

    /**
     * Processes a list of address strings to extract and clean meaningful parts.
     * Filters duplicates and irrelevant segments, builds a formatted address.
     *
     * @param addresses List of address strings
     * @return Formatted address string
     */
    public String processAddress(List<String> addresses) {
        List<String> addressPartsList = new ArrayList<>();

        for (String addressLine : addresses) {
            if (addressLine != null && !addressLine.isEmpty()) {
                String[] parts = addressLine.split(",");
                String partOfAddress = parts[0].trim();

                // If part is just a number (e.g., house number), move to next part
                if (isInteger(partOfAddress) && parts.length > 1) {
                    partOfAddress = parts[1].trim();
                }

                // Clean up administrative region labels
                if (partOfAddress.contains("Upazila") ||
                        partOfAddress.contains("District") ||
                        partOfAddress.contains("Division")) {

                    log.debug("Before cleaning: {}", partOfAddress);
                    String[] splitPart = partOfAddress.split(" ");
                    if (splitPart.length > 2) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < splitPart.length - 1; i++) {
                            sb.append(splitPart[i]);
                            if (i < splitPart.length - 2) {
                                sb.append(" ");
                            }
                        }
                        partOfAddress = sb.toString();
                    } else if (splitPart.length > 0) {
                        partOfAddress = splitPart[0];
                    }
                    log.debug("After cleaning: {}", partOfAddress);
                }

                // Validate and add part if eligible
                if (checkAddressPart(partOfAddress, addressPartsList)) {
                    addressPartsList.add(partOfAddress);
                }
            }
        }

        // Join final address string
        StringBuilder addressText = new StringBuilder();
        for (int i = 0; i < addressPartsList.size(); i++) {
            addressText.append(addressPartsList.get(i));
            if (i < addressPartsList.size() - 1) {
                addressText.append(", ");
            }
        }

        // Add prefix if first word is a number (e.g., "123" -> "House no# 123")
        if (!addressPartsList.isEmpty()) {
            String firstPart = addressPartsList.getFirst();
            String[] firstWords = firstPart.split(" ");
            if (firstWords.length > 0 && isInteger(firstWords[0])) {
                addressText.insert(0, "House no# ");
            }
        }

        String result = addressText.toString();
        log.debug("Final address: {}", result);
        return result.isEmpty() ? "Address not found" : result;
    }

    /**
     * Uses Levenshtein distance to calculate string similarity.
     *
     * @param lhs First string
     * @param rhs Second string
     * @return The edit distance between strings
     */
    private int calculateSimilarity(String lhs, String rhs) {
        int lhsLength = lhs.length();
        int rhsLength = rhs.length();
        int[][] distanceMatrix = new int[lhsLength + 1][rhsLength + 1];

        for (int i = 0; i <= lhsLength; i++) distanceMatrix[i][0] = i;
        for (int j = 0; j <= rhsLength; j++) distanceMatrix[0][j] = j;

        for (int i = 1; i <= lhsLength; i++) {
            for (int j = 1; j <= rhsLength; j++) {
                int cost = (lhs.charAt(i - 1) == rhs.charAt(j - 1)) ? 0 : 1;
                distanceMatrix[i][j] = Math.min(
                        Math.min(
                                distanceMatrix[i - 1][j] + 1,    // deletion
                                distanceMatrix[i][j - 1] + 1),   // insertion
                        distanceMatrix[i - 1][j - 1] + cost      // substitution
                );
            }
        }

        return distanceMatrix[lhsLength][rhsLength];
    }

    /**
     * Checks if two strings are similar enough based on threshold.
     * Returns true if similar, considering multi-word vs single-word behavior.
     *
     * @param lhs First string
     * @param rhs Second string
     * @return True if strings are similar based on threshold
     */
    private boolean similarityCheck(String lhs, String rhs) {
        int maxLen = Math.max(lhs.length(), rhs.length());
        if (maxLen == 0) return false;

        int distance = calculateSimilarity(lhs, rhs);
        double percentage = (1.0 - (double) distance / maxLen) * 100;
        log.debug("Similarity percentage: {} , {} = {}", lhs, rhs, percentage);

        if (percentage > MATCHING_THRESHOLD) {
            if (!isOneWord(lhs) && !isOneWord(rhs)) {
                log.debug("Both are multi-word strings, requiring exact match");
                return lhs.equals(rhs);
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    /**
     * Checks if a given address part is valid based on keywords, duplication, and pattern.
     *
     * @param partOfAddress  Address part to check
     * @param partsOfAddress Existing address parts
     * @return True if the part should be included
     */
    private boolean checkAddressPart(String partOfAddress, List<String> partsOfAddress) {
        List<String> roadKeywords = Arrays.asList(" Rd", "RD", "RD no", "Road NO", "Road Number",
                "RD number", "Road", "ave", "ln", "section", "Street", "St");

        if (partOfAddress.contains("+") || partOfAddress.contains("Unnamed")) return false;
        if (isInteger(partOfAddress)) return false;

        // Check for road keywords
        boolean containsRoadKeyword = roadKeywords.stream()
                .anyMatch(keyword -> partOfAddress.toLowerCase().contains(keyword.toLowerCase()));

        if (containsRoadKeyword) {
            // Avoid duplicate road keywords
            for (String existingPart : partsOfAddress) {
                boolean existingPartHasRoadKeyword = roadKeywords.stream()
                        .anyMatch(keyword -> existingPart.toLowerCase().contains(keyword.toLowerCase()));

                if (existingPartHasRoadKeyword) {
                    return false;
                }
            }
        }

        // Avoid similarity-based duplicates
        for (String otherPart : partsOfAddress) {
            if (similarityCheck(partOfAddress, otherPart)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Checks if string is an integer.
     *
     * @param str String to check
     * @return True if string can be parsed as an integer
     */
    private boolean isInteger(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if string contains more than one word.
     *
     * @param str String to check
     * @return True if string contains more than one word
     */
    private boolean isOneWord(String str) {
        String[] words = str.trim().split("\\s+");
        log.debug("Word count check: {} {}", str, words.length);
        return words.length > 1;
    }
}