package com.calpano.vectorshapes.value;

import java.util.ArrayList;
import java.util.List;

/** Reads numbers as SVG writes them, without regular expressions, which J2CL lacks. */
final class SvgNumbers {

    private SvgNumbers() {
    }

    static boolean isSpace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    /** Without SVG's white space at both ends; {@link String#trim} removes more. */
    static String trim(String text) {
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

    /** Whether the text is an SVG number: sign, digits with at most one point, and an optional exponent. */
    static boolean isNumber(String text) {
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
