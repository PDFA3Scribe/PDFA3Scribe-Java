package io.github.pdfa3scribe.impl.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class DateFormatter {

    public static String formatDateTime(String inputDateTime, String outputFormat) {
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern(outputFormat, Locale.ENGLISH);

        try {
            // ลอง parse เป็น LocalDateTime ก่อน
            LocalDateTime dateTime = LocalDateTime.parse(inputDateTime);
            return dateTime.format(outputFormatter);
        } catch (DateTimeParseException e1) {
            try {
                // ถ้าไม่ได้ แปลว่าอาจเป็น LocalDate ธรรมดา
                LocalDate date = LocalDate.parse(inputDateTime);
                return date.format(outputFormatter);
            } catch (DateTimeParseException e2) {
                // ถ้ายังไม่ได้อีก แปลว่า format ผิดจริง ๆ
                throw new RuntimeException("Unsupported date format: " + inputDateTime);
            }
        }
    }
}