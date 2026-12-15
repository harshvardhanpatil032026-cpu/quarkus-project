package com.my.proj.dto;

/** DEMO-80: the accepted phone format, shared by every request that carries a phone number. */
public final class PhoneFormat {

    /** 7 to 15 digits, an optional leading "+", and single spaces or dashes between digits. */
    public static final String REGEX = "^\\+?[0-9]([ -]?[0-9]){6,14}$";
    public static final String MESSAGE =
            "phone must have 7 to 15 digits, with an optional leading + and spaces or dashes between digits";

    private PhoneFormat() {
    }

    /** Trims the phone; a blank phone means "no phone" and becomes null. */
    static String normalise(String phone) {
        if (phone == null) {
            return null;
        }
        String trimmed = phone.strip();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
