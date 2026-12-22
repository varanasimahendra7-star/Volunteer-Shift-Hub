package edu.sst.volunteershifthub.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class FieldUtils {

    private FieldUtils() {
    }

    static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " cannot be null or blank");
        }
        return value.trim();
    }

    static Set<String> normalizeTags(List<String> tags, String fieldName) {
        if (tags == null || tags.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must contain at least one value");
        }

        Set<String> cleaned = new LinkedHashSet<>();
        Set<String> seenLower = new HashSet<>();
        for (String tag : tags) {
            String trimmed = requireText(tag, fieldName);
            if (seenLower.add(trimmed.toLowerCase(Locale.ROOT))) {
                cleaned.add(trimmed);
            }
        }
        return cleaned;
    }
}
