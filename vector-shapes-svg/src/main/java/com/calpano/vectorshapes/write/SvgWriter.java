package com.calpano.vectorshapes.write;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.element.SvgCharacters;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgNode;
import com.calpano.vectorshapes.element.SvgRawXml;

/** Renders nodes as SVG. Immutable: each {@code with...} returns a changed copy. */
public final class SvgWriter {

    /**
     * Two spaces of indentation, six decimals, no XML declaration: for SVG inside HTML. A file of its own wants
     * {@link #FILE}, since some readers, such as Graphviz, refuse an image without the declaration.
     */
    public static final SvgWriter DEFAULT = new SvgWriter(2, NumberFormat.DEFAULT, false, true, false);

    /** Like {@link #DEFAULT}, but starts with {@code <?xml version="1.0" encoding="UTF-8"?>}, for a file. */
    public static final SvgWriter FILE = DEFAULT.withDeclaration(true);

    /** Everything on one line. */
    public static final SvgWriter COMPACT = DEFAULT.withIndent(-1);

    private static final String SVG = "http://www.w3.org/2000/svg";
    private static final String XLINK = "http://www.w3.org/1999/xlink";
    private static final String EVENTS = "http://www.w3.org/2001/xml-events";

    private final int indent;
    private final NumberFormat numbers;
    private final boolean declaration;
    private final boolean namespaces;
    private final boolean lenientText;

    private SvgWriter(int indent, NumberFormat numbers, boolean declaration, boolean namespaces,
            boolean lenientText) {
        this.lenientText = lenientText;
        this.indent = indent;
        this.numbers = numbers;
        this.declaration = declaration;
        this.namespaces = namespaces;
    }

    /** Spaces per level; negative for no line breaks at all. */
    public SvgWriter withIndent(int spaces) {
        return new SvgWriter(spaces, numbers, declaration, namespaces, lenientText);
    }

    /**
     * Rounds numbers to this many decimals.
     *
     * @throws IllegalArgumentException unless decimals is 0 to 9
     */
    public SvgWriter withDecimals(int decimals) throws IllegalArgumentException {
        return new SvgWriter(indent, NumberFormat.decimals(decimals), declaration, namespaces, lenientText);
    }

    /** Writes numbers in this format, for output that has to match another writer's bytes. */
    public SvgWriter withNumbers(NumberFormat format) {
        return new SvgWriter(indent, format, declaration, namespaces, lenientText);
    }

    /**
     * Whether character data escapes only {@code &} and {@code <}, as XML requires, and leaves {@code >} as it is.
     * Attributes are always escaped in full.
     */
    public SvgWriter withLenientText(boolean value) {
        return new SvgWriter(indent, numbers, declaration, namespaces, value);
    }

    /** Whether to start with {@code <?xml ...?>}. */
    public SvgWriter withDeclaration(boolean value) {
        return new SvgWriter(indent, numbers, value, namespaces, lenientText);
    }

    /** Whether the outermost element declares its namespaces; leave them out only to embed it in other SVG. */
    public SvgWriter withNamespaces(boolean value) {
        return new SvgWriter(indent, numbers, declaration, value, lenientText);
    }

    /**
     * Writes a whole drawing, or a part of one.
     *
     * @throws IllegalArgumentException if a text has a character that XML cannot contain
     */
    public String write(SvgNode node) throws IllegalArgumentException {
        StringBuilder b = new StringBuilder();
        if (declaration) {
            b.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            if (indent >= 0) {
                b.append('\n');
            }
        }
        node(b, node, 0, indent >= 0, namespaces);
        if (indent >= 0 && node instanceof SvgElement<?>) {
            b.append('\n');
        }
        return b.toString();
    }

    private void node(StringBuilder b, SvgNode node, int depth, boolean breaks, boolean root) {
        if (node instanceof SvgCharacters text) {
            escape(b, text.characters(), false, lenientText);
        } else if (node instanceof SvgRawXml raw) {
            b.append(raw.xml());
        } else if (node instanceof SvgElement<?> element) {
            element(b, element, depth, breaks, root);
        }
    }

    private void element(StringBuilder b, SvgElement<?> element, int depth, boolean breaks, boolean root) {
        b.append('<').append(element.tag());
        if (root) {
            namespaces(b, element);
        }
        for (String name : element.attributeNames()) {
            attribute(b, name, element.attributeText(name, numbers));
        }
        if (element.children().isEmpty()) {
            b.append("/>");
            return;
        }
        b.append('>');
        boolean inner = breaks && !hasText(element);
        for (SvgNode child : element.children()) {
            if (inner) {
                newLine(b, depth + 1);
            }
            node(b, child, depth + 1, inner, false);
        }
        if (inner) {
            newLine(b, depth);
        }
        b.append("</").append(element.tag()).append('>');
    }

    /** Whether white space between the children would be part of the text. */
    private static boolean hasText(SvgElement<?> element) {
        if (element.tag().equals("text") || element.tag().equals("textArea") || element.tag().equals("tspan")
                || element.tag().equals("textPath")) {
            return true;
        }
        for (SvgNode child : element.children()) {
            if (!(child instanceof SvgElement<?>)) {
                return true;
            }
        }
        return false;
    }

    private void newLine(StringBuilder b, int depth) {
        b.append('\n');
        for (int i = 0; i < depth * indent; i++) {
            b.append(' ');
        }
    }

    private static void namespaces(StringBuilder b, SvgElement<?> root) {
        boolean[] used = new boolean[2];
        root.visit(element -> {
            used[1] |= element.tag().startsWith("ev:");
            for (String name : element.attributeNames()) {
                used[0] |= name.startsWith("xlink:");
                used[1] |= name.startsWith("ev:");
            }
        });
        namespace(b, root, "xmlns", SVG, true);
        namespace(b, root, "xmlns:xlink", XLINK, used[0]);
        namespace(b, root, "xmlns:ev", EVENTS, used[1]);
    }

    private static void namespace(StringBuilder b, SvgElement<?> root, String name, String uri, boolean used) {
        if (used && root.attribute(name) == null) {
            attribute(b, name, uri);
        }
    }

    private static void attribute(StringBuilder b, String name, String value) {
        b.append(' ').append(name).append("=\"");
        escape(b, value, true, false);
        b.append('"');
    }

    private static void escape(StringBuilder b, String text, boolean attribute, boolean lenient) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '&') {
                b.append("&amp;");
            } else if (c == '<') {
                b.append("&lt;");
            } else if (c == '>' && !lenient) {
                b.append("&gt;");
            } else if (c == '"' && attribute) {
                b.append("&quot;");
            } else if (c == '\r' || attribute && (c == '\n' || c == '\t')) {
                b.append("&#").append((int) c).append(';');
            } else if (c >= 0xD800 && c <= 0xDBFF && i + 1 < text.length() && isLowSurrogate(text.charAt(i + 1))) {
                b.append(c).append(text.charAt(i + 1));
                i++;
            } else if (c < ' ' && c != '\n' && c != '\t' || c >= 0xD800 && c <= 0xDFFF || c >= 0xFFFE) {
                throw new IllegalArgumentException("XML cannot contain character " + (int) c + " at index " + i);
            } else {
                b.append(c);
            }
        }
    }

    private static boolean isLowSurrogate(char c) {
        return c >= 0xDC00 && c <= 0xDFFF;
    }
}
