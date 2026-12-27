package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

/**
 * The value of a CSS variable, such as {@code var(--accent)}, as a color or paint. Browsers look it up, few other programs
 * do. Not in SVG Tiny.
 *
 * @param name     with its dashes, {@code --accent}; upper and lower case are not the same
 * @param fallback for where the variable is not set; may be null
 */
public record SvgVariable(String name, IPaint fallback) implements IColor {

    /** @throws IllegalArgumentException if the name does not start with two dashes, or has other than letters, digits, - and _ */
    public SvgVariable {
        if (!isName(name)) {
            throw new IllegalArgumentException("not the name of a variable: " + name);
        }
    }

    /** Without a fallback. */
    public SvgVariable(String name) {
        this(name, null);
    }

    /** Whether the text is meant to be a variable, which {@link #parse} may still refuse. */
    static boolean isVariable(String text) {
        return text.length() > 4 && text.substring(0, 4).equalsIgnoreCase("var(");
    }

    /**
     * Reads {@code var(--name)}, or {@code var(--name, fallback)} with what {@link IPaint#of} reads.
     *
     * @throws IllegalArgumentException if it is neither
     */
    public static SvgVariable parse(String text) throws IllegalArgumentException {
        String variable = SvgNumbers.trim(text);
        if (!isVariable(variable) || !variable.endsWith(")")) {
            throw new IllegalArgumentException("not a variable: " + text);
        }
        String inner = variable.substring(4, variable.length() - 1);
        int comma = inner.indexOf(',');
        return comma < 0 ? new SvgVariable(SvgNumbers.trim(inner))
                : new SvgVariable(SvgNumbers.trim(inner.substring(0, comma)), IPaint.of(inner.substring(comma + 1)));
    }

    /** Leaves out the escapes that CSS has for other characters. */
    private static boolean isName(String name) {
        if (name == null || name.length() < 3 || !name.startsWith("--")) {
            return false;
        }
        for (int i = 2; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!(c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '-' || c == '_' || c >= 0x80)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toSvg(NumberFormat format) {
        return "var(" + name + (fallback == null ? "" : ", " + fallback.toSvg(format)) + ")";
    }
}
