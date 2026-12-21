package com.calpano.vectorshapes.attribute;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads and changes CSS declaration lists, as in the {@code style} attribute: {@code fill: red; stroke: blue}. A
 * {@code ;} inside quotes or parentheses does not end a declaration; comments are dropped.
 */
public final class CssDeclarations {

    private CssDeclarations() {
    }

    /**
     * The value of the last declaration of the property, without {@code !important}, or null if there is none. Property
     * names are compared ignoring case.
     */
    public static String value(String declarations, String name) {
        String found = null;
        for (String declaration : split(declarations)) {
            String value = value(declaration, name, true);
            if (value != null) {
                found = value;
            }
        }
        return found;
    }

    /**
     * The declarations with all of the property replaced by one at the end, or removed if value is null. Null if no
     * declaration is left. Declarations are written as {@code name: value} and separated by {@code "; "}.
     */
    public static String with(String declarations, String name, String value) {
        List<String> kept = new ArrayList<>();
        for (String declaration : declarations == null ? List.<String>of() : split(declarations)) {
            if (value(declaration, name, false) == null && !declaration.trim().isEmpty()) {
                kept.add(declaration.trim());
            }
        }
        if (value != null) {
            kept.add(name + ": " + value);
        }
        return kept.isEmpty() ? null : String.join("; ", kept);
    }

    /** The declarations, as written but without comments. */
    private static List<String> split(String declarations) {
        List<String> result = new ArrayList<>();
        int depth = 0;
        char quote = 0;
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < declarations.length(); i++) {
            char c = declarations.charAt(i);
            if (quote != 0) {
                current.append(c);
                if (c == '\\' && i + 1 < declarations.length()) {
                    current.append(declarations.charAt(++i));
                } else if (c == quote) {
                    quote = 0;
                }
            } else if (c == '/' && i + 1 < declarations.length() && declarations.charAt(i + 1) == '*') {
                int end = declarations.indexOf("*/", i + 2);
                i = end < 0 ? declarations.length() - 1 : end + 1;
            } else if (c == ';' && depth == 0) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                if (c == '"' || c == '\'') {
                    quote = c;
                } else if (c == '(') {
                    depth++;
                } else if (c == ')' && depth > 0) {
                    depth--;
                }
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }

    /** The value of one declaration if it declares that property, else null; without {@code !important} if asked. */
    private static String value(String declaration, String name, boolean withoutImportant) {
        int colon = declaration.indexOf(':');
        if (colon < 0 || !declaration.substring(0, colon).trim().equalsIgnoreCase(name)) {
            return null;
        }
        String value = declaration.substring(colon + 1).trim();
        int bang = value.lastIndexOf('!');
        if (withoutImportant && bang >= 0 && value.substring(bang + 1).trim().equalsIgnoreCase("important")) {
            value = value.substring(0, bang).trim();
        }
        return value;
    }
}
