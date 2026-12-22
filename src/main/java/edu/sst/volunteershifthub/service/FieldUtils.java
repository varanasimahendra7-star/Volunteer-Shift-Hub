package edu.sst.volunteershifthub.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

class FieldUtils {

    static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " cannot be blank");
        }
        return value.trim();
    }

    static Set<String> normalizeTags(List<String> tags, String fieldName) {
        if (tags == null || tags.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must have at least one tag");
        }

        Set<String> cleaned = new LinkedHashSet<>();
        Set<String> seen = new HashSet<>();
        for (String tag : tags) {
            String trimmed = requireText(tag, fieldName);
            if (seen.add(trimmed.toLowerCase())) {
                cleaned.add(trimmed);
            }
        }
        return cleaned;
    }
}
