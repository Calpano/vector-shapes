package com.calpano.vectorshapes.value;

import java.util.ArrayList;
import java.util.List;

/** Reads numbers as SVG writes them, without regular expressions, which J2CL lacks. Public for the parser. */
public final class SvgNumbers {

    private SvgNumbers() {
    }

    public static boolean isSpace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    /** Without SVG's white space at both ends; {@link String#trim} removes more. */
    public static String trim(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && isSpace(text.charAt(start))) {
            start++;
        }
        while (end > start && isSpace(text.charAt(end - 1))) {
            end--;
        }
        return text.substring(start, end);
    }

    /** The parts between white space and commas, at most one comma between two. */
    static String[] split(String text) {
        List<String> parts = new ArrayList<>();
        StringBuilder part = new StringBuilder();
        int commas = 0;
        for (char c : (trim(text) + " ").toCharArray()) {
            if (isSpace(c) || c == ',') {
                if (part.length() > 0) {
                    parts.add(part.toString());
                    part.setLength(0);
                    commas = 0;
                }
                if (c == ',' && (++commas > 1 || parts.isEmpty())) {
                    return new String[0];
                }
            } else {
                part.append(c);
            }
        }
        return commas > 0 ? new String[0] : parts.toArray(new String[0]);
    }

    /**
     * The numbers of a list, after {@link String#trim}: apart by white space, one comma, or nothing where that is
     * clear, as in {@code 1-2} or {@code 1.5.5}.
     *
     * @throws IllegalArgumentException where there is something else
     */
    public static List<Double> numbers(String text) throws IllegalArgumentException {
        String t = text.trim();
        List<Double> result = new ArrayList<>();
        int at = 0;
        while (at < t.length()) {
            if (!result.isEmpty()) {
                while (at < t.length() && isSpace(t.charAt(at))) {
                    at++;
                }
                if (at < t.length() && t.charAt(at) == ',') {
                    at++;
                }
                while (at < t.length() && isSpace(t.charAt(at))) {
                    at++;
                }
            }
            int end = numberEnd(t, at);
            if (end < 0) {
                throw new IllegalArgumentException("no number at " + at + ": " + text);
            }
            result.add(Double.parseDouble(t.substring(at, end)));
            at = end;
        }
        return result;
    }

    /** Where the longest number that starts at {@code at} ends, or -1 if none starts there. */
    private static int numberEnd(String t, int at) {
        int i = at;
        int n = t.length();
        if (i < n && (t.charAt(i) == '+' || t.charAt(i) == '-')) {
            i++;
        }
        int digits = 0;
        while (i < n && isDigit(t.charAt(i))) {
            i++;
            digits++;
        }
        if (i < n && t.charAt(i) == '.' && (digits > 0 || i + 1 < n && isDigit(t.charAt(i + 1)))) {
            i++;
            while (i < n && isDigit(t.charAt(i))) {
                i++;
                digits++;
            }
        }
        if (digits == 0) {
            return -1;
        }
        if (i < n && (t.charAt(i) == 'e' || t.charAt(i) == 'E')) {
            int j = i + 1;
            if (j < n && (t.charAt(j) == '+' || t.charAt(j) == '-')) {
                j++;
            }
            int k = j;
            while (k < n && isDigit(t.charAt(k))) {
                k++;
            }
            if (k > j) {
                i = k;
            }
        }
        return i;
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    /** White space as {@code \\s} in Java's regular expressions. */
    private static boolean isJavaSpace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\u000B' || c == '\f' || c == '\r';
    }

    /**
     * Splits a trimmed text at runs of white space if {@code separator} is 0, else at that character with the white
     * space around it, without empty parts at the end: as {@link String#split} does with such a regular expression.
     */
    public static List<String> split(String trimmed, char separator) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        for (int i = 0; i <= trimmed.length(); i++) {
            boolean end = i == trimmed.length();
            char c = end ? 0 : trimmed.charAt(i);
            if (separator == 0) {
                if (end || isJavaSpace(c)) {
                    if (i > start) {
                        parts.add(trimmed.substring(start, i));
                    }
                    start = i + 1;
                }
            } else if (end || c == separator) {
                int a = start;
                int b = i;
                while (a < b && isJavaSpace(trimmed.charAt(a))) {
                    a++;
                }
                while (b > a && isJavaSpace(trimmed.charAt(b - 1))) {
                    b--;
                }
                parts.add(trimmed.substring(a, b));
                start = i + 1;
            }
        }
        while (!parts.isEmpty() && parts.get(parts.size() - 1).isEmpty()) {
            parts.remove(parts.size() - 1);
        }
        return parts;
    }

    /** Whether the text is an SVG number: sign, digits with at most one point, and an optional exponent. */
    public static boolean isNumber(String text) {
        int i = 0;
        int n = text.length();
        if (i < n && (text.charAt(i) == '+' || text.charAt(i) == '-')) {
            i++;
        }
        int digits = 0;
        while (i < n && Character.isDigit(text.charAt(i))) {
            i++;
            digits++;
        }
        if (i < n && text.charAt(i) == '.') {
            i++;
            while (i < n && Character.isDigit(text.charAt(i))) {
                i++;
                digits++;
            }
        }
        if (digits == 0) {
            return false;
        }
        if (i < n && (text.charAt(i) == 'e' || text.charAt(i) == 'E')) {
            i++;
            if (i < n && (text.charAt(i) == '+' || text.charAt(i) == '-')) {
                i++;
            }
            int exponent = 0;
            while (i < n && Character.isDigit(text.charAt(i))) {
                i++;
                exponent++;
            }
            if (exponent == 0) {
                return false;
            }
        }
        return i == n;
    }
}
