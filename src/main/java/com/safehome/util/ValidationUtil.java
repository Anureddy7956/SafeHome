package com.safehome.util;

import java.util.regex.Pattern;

/**
 * String handling utilities (Advanced Java concept: String / StringBuilder / regex).
 */
public final class ValidationUtil {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^[6-9]\\d{9}$");   // Indian mobile number
    private static final Pattern NAME  = Pattern.compile("^[A-Za-z][A-Za-z .']{1,79}$");

    private ValidationUtil() { }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String s) {
        return !isBlank(s) && EMAIL.matcher(s.trim()).matches();
    }

    /** Accepts "9876543210", "+91 98765 43210", "098765-43210". */
    public static boolean isValidPhone(String s) {
        return !isBlank(s) && PHONE.matcher(normalizePhone(s)).matches();
    }

    public static boolean isValidName(String s) {
        return !isBlank(s) && NAME.matcher(s.trim()).matches();
    }

    /** Keeps only the last 10 digits of a phone number. */
    public static String normalizePhone(String s) {
        if (s == null) return "";
        String digits = s.replaceAll("\\D", "");
        if (digits.length() > 10) digits = digits.substring(digits.length() - 10);
        return digits;
    }

    /** Trims and limits the length of user input. */
    public static String clean(String s, int maxLen) {
        if (s == null) return "";
        String t = s.trim().replaceAll("\\s+", " ");
        return t.length() > maxLen ? t.substring(0, maxLen) : t;
    }

    /** "john smith" -> "John Smith" */
    public static String toTitleCase(String s) {
        if (isBlank(s)) return "";
        StringBuilder sb = new StringBuilder();
        for (String word : s.trim().toLowerCase().split("\\s+")) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return sb.toString();
    }

    public static int parseInt(String s, int defaultValue) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
