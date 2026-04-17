package edu.classproject.profile;

import java.util.regex.Pattern;

/**
 * Validation rules:
 * - label   : not blank, max 50 chars (e.g. "Home", "Work")
 * - line1   : not blank, max 200 chars
 * - city    : not blank, max 100 chars
 * - state   : not blank, max 100 chars
 * - postalCode: matches US ZIP format 12345 or 12345-6789
 */
public record Address(String label, String line1, String city, String state, String postalCode) {

    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^\\d{5}(-\\d{4})?$");

    public Address {
        requireNonBlank(label, "label");
        if (label.length() > 50) throw new IllegalArgumentException("label must be 50 characters or fewer");

        requireNonBlank(line1, "line1");
        if (line1.length() > 200) throw new IllegalArgumentException("line1 must be 200 characters or fewer");

        requireNonBlank(city, "city");
        if (city.length() > 100) throw new IllegalArgumentException("city must be 100 characters or fewer");

        requireNonBlank(state, "state");
        if (state.length() > 100) throw new IllegalArgumentException("state must be 100 characters or fewer");

        requireNonBlank(postalCode, "postalCode");
        if (!POSTAL_CODE_PATTERN.matcher(postalCode.trim()).matches()) {
            throw new IllegalArgumentException(
                    "postalCode must be a valid US ZIP code (e.g. 12345 or 12345-6789), got: '" + postalCode + "'");
        }
        postalCode = postalCode.trim();
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }
}
