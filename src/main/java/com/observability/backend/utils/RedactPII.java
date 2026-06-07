package com.observability.backend.utils;

import java.util.regex.Pattern;

public class RedactPII {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\b(?:\\+\\d{1,3}[ -]?)?(?:\\(?\\d{3}\\)?[ -]?|\\d{3}[ -]?)\\d{3}[ -]?\\d{4}\\b");

    public static String redact(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        String redacted = EMAIL_PATTERN.matcher(value).replaceAll("[REDACTED]");
        return PHONE_PATTERN.matcher(redacted).replaceAll("[REDACTED]");
    }
}
