package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

import java.util.LinkedHashMap;
import java.util.Map;

/** Reads and writes the value of the CSS property {@code font-variation-settings}: {@code 'wght' 650, 'GRAD' -50}. */
public final class FontVariations {

    /** The name of the CSS property. */
    public static final String PROPERTY = "font-variation-settings";

    private FontVariations() {
    }

    /** The axes by their tags, in order; empty for {@code normal}; null if the text cannot be read. */
    public static Map<String, Double> read(String text) {
        Map<String, Double> axes = new LinkedHashMap<>();
        String trimmed = text.trim();
        if (trimmed.equals("normal")) {
            return axes;
        }
        for (String item : SvgNumbers.split(trimmed, ',')) {
            String setting = item.trim();
            char quote = setting.isEmpty() ? 0 : setting.charAt(0);
            int end = quote == '"' || quote == '\'' ? setting.indexOf(quote, 1) : -1;
            if (end < 0) {
                return null;
            }
            String tag = setting.substring(1, end);
            String number = setting.substring(end + 1).trim();
            if (!isTag(tag) || !SvgNumbers.isNumber(number)) {
                return null;
            }
            axes.put(tag, Double.valueOf(number));
        }
        return axes;
    }

    /**
     * The value for these axes, with each tag in single quotes so that it needs no escaping in an attribute;
     * {@code normal} if there are none.
     *
     * @throws IllegalArgumentException if a tag is not four printable ASCII characters, or a value not finite
     */
    public static String write(Map<String, Double> axes) throws IllegalArgumentException {
        if (axes.isEmpty()) {
            return "normal";
        }
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, Double> axis : axes.entrySet()) {
            if (!isTag(axis.getKey())) {
                throw new IllegalArgumentException("an axis tag is four printable ASCII characters: " + axis.getKey());
            }
            if (b.length() > 0) {
                b.append(", ");
            }
            b.append('\'').append(axis.getKey()).append("' ").append(NumberFormat.DEFAULT.format(axis.getValue()));
        }
        return b.toString();
    }

    /** Whether the text is an OpenType tag that a quoted CSS string can hold as it is. */
    private static boolean isTag(String tag) {
        if (tag == null || tag.length() != 4) {
            return false;
        }
        for (int i = 0; i < 4; i++) {
            char c = tag.charAt(i);
            if (c < 0x20 || c > 0x7E || c == '\'' || c == '"' || c == '\\') {
                return false;
            }
        }
        return true;
    }
}
