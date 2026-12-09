package com.my.proj.dto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** The dd/mm/yyyy text form of a date of birth, shared by the request and response records. */
public final class DateOfBirth {

    /** Empty is allowed: on update it removes the date of birth. */
    public static final String FORMAT_REGEX = "^$|^\\d{2}/\\d{2}/\\d{4}$";
    public static final String FORMAT_MESSAGE = "dateOfBirth must be in dd/mm/yyyy format";

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DateOfBirth() {
    }

    public static String format(LocalDate date) {
        return FORMAT.format(date);
    }

    /** @throws IllegalArgumentException if the text is not a real calendar date in dd/mm/yyyy */
    public static LocalDate parse(String text) {
        try {
            return LocalDate.parse(text, FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(FORMAT_MESSAGE + " and be a real date");
        }
    }
}
