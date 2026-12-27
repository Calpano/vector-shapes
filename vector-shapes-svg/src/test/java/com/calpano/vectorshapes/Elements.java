package com.calpano.vectorshapes;

import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgSpec;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** The element classes by tag, and what W3C's element table says about them. */
final class Elements {

    /** A row of the element table. */
    record Row(String tag, String properties, Set<String> attributes, Set<String> children) {
    }

    private Elements() {
    }

    static SvgElement<?> create(String tag) {
        String name = tag.startsWith("ev:") ? tag.substring(3) : tag;
        StringBuilder simple = new StringBuilder("Svg");
        for (String part : name.split("-")) {
            simple.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        if (tag.equals("svg")) {
            return new SvgRoot();
        }
        try {
            return (SvgElement<?>) Class.forName(SvgElement.class.getPackageName() + "." + simple)
                    .getConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("no class for " + tag, e);
        }
    }

    static Map<String, Row> table() {
        Map<String, Row> rows = new LinkedHashMap<>();
        try (InputStream in = Elements.class.getResourceAsStream("/spec/element-table.tsv")) {
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (!line.startsWith("#")) {
                    String[] cells = line.split("\t", -1);
                    Set<String> children = cells[3].equals("as-parent") ? null : words(cells[3]);
                    String tag = prefixed(cells[0]);
                    rows.put(tag, new Row(tag, cells[1], words(cells[2]), children));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return rows;
    }

    private static Set<String> words(String text) {
        Set<String> result = new TreeSet<>();
        for (String word : text.split(" ")) {
            if (!word.isEmpty()) {
                result.add(word.equals("handler") || word.equals("listener") ? prefixed(word) : word);
            }
        }
        return result;
    }

    private static String prefixed(String tag) {
        return tag.equals("listener") ? "ev:listener" : tag;
    }

    /**
     * The tags from {@code svg} to an element of this tag, where the schema allows it. The schema has
     * {@code tbreak} right in {@code textArea} commented out, though the specification's text allows it.
     */
    static List<String> pathTo(String tag) {
        if (tag.startsWith("feFunc")) {
            return List.of("svg", "filter", "feComponentTransfer", tag);
        }
        if (tag.endsWith("Light")) {
            return List.of("svg", "filter", "feDiffuseLighting", tag);
        }
        if (tag.equals("feMergeNode")) {
            return List.of("svg", "filter", "feMerge", tag);
        }
        if (tag.startsWith("fe")) {
            return List.of("svg", "filter", tag);
        }
        switch (tag) {
            case "svg":
                return List.of("svg");
            case "stop":
                return List.of("svg", "linearGradient", "stop");
            case "tspan":
            case "textPath":
                return List.of("svg", "text", tag);
            case "tbreak":
                return List.of("svg", "textArea", "tspan", "tbreak");
            case "mpath":
                return List.of("svg", "rect", "animateMotion", "mpath");
            case "glyph":
            case "missing-glyph":
            case "hkern":
                return List.of("svg", "font", tag);
            case "font-face-src":
                return List.of("svg", "font-face", "font-face-src");
            case "font-face-uri":
                return List.of("svg", "font-face", "font-face-src", "font-face-uri");
            case "animate":
            case "animateColor":
            case "animateMotion":
            case "animateTransform":
            case "set":
            case "discard":
                return List.of("svg", "rect", tag);
            default:
                return List.of("svg", tag);
        }
    }

    /** All tags, those beyond SVG Tiny included, sorted. */
    static Set<String> tags() {
        return new TreeSet<>(SvgSpec.tags(SvgProfile.EXTENDED));
    }
}
