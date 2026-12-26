package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

class FieldUtils {

    static String requireText(String value, String fieldName, int min, int max) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(fieldName + " cannot be blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new InvalidRequestException(
                    fieldName + " must be between " + min + " and " + max + " characters"
            );
        }
        return trimmed;
    }

    static String requireEmail(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException("email cannot be blank");
        }
        if (value.length() > 254) {
            throw new InvalidRequestException("email must be at most 254 characters");
        }
        return value;
    }

    static Set<String> normalizeTags(List<String> tags, String fieldName) {
        if (tags == null) {
            throw new InvalidRequestException(fieldName + " is required");
        }
        if (tags.size() > 10) {
            throw new InvalidRequestException(fieldName + " cannot contain more than 10 tags");
        }

        Set<String> cleaned = new LinkedHashSet<>();
        Set<String> seen = new HashSet<>();
        for (String tag : tags) {
            String trimmed = requireText(tag, fieldName, 1, 40);
            if (seen.add(trimmed.toLowerCase())) {
                cleaned.add(trimmed);
            }
        }
        return cleaned;
    }

    static String normalizeSearchTag(String tag) {
        return requireText(tag, "tag", 1, 40);
    }

    static Pageable pageSortedById(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("page must be at least 0");
        }
        if (size < 1 || size > 100) {
            throw new InvalidRequestException("size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}
