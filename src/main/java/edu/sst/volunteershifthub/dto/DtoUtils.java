package edu.sst.volunteershifthub.dto;

import java.util.List;

final class DtoUtils {

    private DtoUtils() {
    }

    static String trim(String value) {
        return value == null ? null : value.trim();
    }

    static List<String> trimList(List<String> values) {
        if (values == null) {
            return null;
        }
        return values.stream()
                .map(DtoUtils::trim)
                .toList();
    }
}
