package com.rental.system.util;

import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateTimeParseUtil {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateTimeParseUtil() {}

    public static LocalDateTime parseStart(String input) {
        if (!StringUtils.hasText(input)) return null;
        String s = input.trim();
        // 支持 yyyy-MM-dd
        if (s.length() == 10) {
            LocalDate d = LocalDate.parse(s, DATE);
            return d.atStartOfDay();
        }
        // 支持 yyyy-MM-dd HH:mm:ss
        try {
            return LocalDateTime.parse(s, DATETIME);
        } catch (DateTimeParseException e) {
            // 兼容 ISO 8601: yyyy-MM-ddTHH:mm:ss
            try {
                return LocalDateTime.parse(s);
            } catch (DateTimeParseException ignore) {
                throw e;
            }
        }
    }

    public static LocalDateTime parseEnd(String input) {
        if (!StringUtils.hasText(input)) return null;
        String s = input.trim();
        if (s.length() == 10) {
            LocalDate d = LocalDate.parse(s, DATE);
            // 当天 23:59:59
            return d.atTime(23, 59, 59);
        }
        try {
            return LocalDateTime.parse(s, DATETIME);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(s);
            } catch (DateTimeParseException ignore) {
                throw e;
            }
        }
    }
}

