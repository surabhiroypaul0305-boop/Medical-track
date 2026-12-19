package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class DateUtil {
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() { }

    public static LocalDateTime parseDateTime(String text) throws InvalidDataException {
        Validator.requireNotBlank(text, "Date and time");
        try {
            return LocalDateTime.parse(text.trim(), DATE_TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException("Date and time",
                    "Invalid date and time '" + text + "'. Expected yyyy-MM-dd HH:mm",e);
        }
    }

    public static String format(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME_FORMAT);
    }
}
