package com.calpano.vectorshapes.read;

import com.calpano.portabletext.xml.XmlBytes;
import com.calpano.portabletext.xml.XmlHandler;
import com.calpano.portabletext.xml.XmlReader;
import com.calpano.portabletext.xml.XmlTag;
import com.calpano.vectorshapes.attribute.SvgAttribute;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgCharacters;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgElements;
import com.calpano.vectorshapes.element.SvgRawXml;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgNumbers;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads SVG into the model. Runs where J2CL does: XML is read by portable-text-xml, values by the attributes of
 * {@link SvgAttributes}. Immutable: each {@code with...} returns a changed copy.
 *
 * <p>What the model has no class for is kept as {@link SvgRawXml} with its source: comments, processing instructions,
 * and elements of other namespaces or that the model does not know, with all they contain. Attributes the model does
 * not know stay text, and so do values their type cannot express, such as {@code inherit}. CDATA becomes text. What
 * comes before and after the root element, such as the XML declaration and the {@code DOCTYPE}, is not kept; entities
 * that the {@code DOCTYPE} declares are replaced, except in what is kept as source. Line ends become {@code \n}, as
 * XML has them, also in what is kept as source. Elements and attributes of SVG, XLink and XML Events get the prefixes
 * of {@link SvgAttributes}, whatever prefix the file binds to their namespace; an {@code xmlns} that would take an SVG
 * element out of SVG when it is written without a prefix is left out.
 *
 * <p>Mistakes that leave no doubt what was meant, such as a prefix without a namespace, are passed over.
 */
public final class SvgParser {

    /** Typed values, and all white space and comments, so that writing it gives back the layout of the file. */
    public static final SvgParser DEFAULT = new SvgParser(true, true);

    private static final String SVG = "http://www.w3.org/2000/svg";
    private static final String XLINK = "http://www.w3.org/1999/xlink";
    private static final String EVENTS = "http://www.w3.org/2001/xml-events";
    private static final String XML = "http://www.w3.org/XML/1998/namespace";

    private final boolean typed;
    private final boolean whiteSpace;

    private SvgParser(boolean typed, boolean whiteSpace) {
        this.typed = typed;
        this.whiteSpace = whiteSpace;
    }

    /** Whether values are read into their Java types; with false all stay the text they are, which is faster. */
    public SvgParser withTypedValues(boolean value) {
        return new SvgParser(value, whiteSpace);
    }

    /**
     * Whether to keep text of white space only between elements. With false the writer indents the result as its own,
     * but white space in {@code text}, {@code tspan}, {@code textPath} and {@code textArea} is kept, where it is shown.
     */
    public SvgParser withWhiteSpace(boolean value) {
        return new SvgParser(typed, value);
    }

    /**
     * Reads the bytes of a file, in the encoding that its byte order mark or XML declaration names, else UTF-8.
     *
     * @throws IllegalArgumentException if it is no SVG, see {@link #parse(String)}
     */
    public SvgRoot parse(byte[] file) throws IllegalArgumentException {
        return parse(XmlBytes.decode(file));
    }

    /**
     * Reads the text of a file.
     *
     * @throws IllegalArgumentException if there is no root element, the root is no {@code svg}, or part of the XML
     *     cannot be read at all, such as a tag that does not end
     */
    public SvgRoot parse(String svg) throws IllegalArgumentException {
        Builder builder = new Builder(svg);
        XmlReader.read(svg, builder);
        if (builder.error != null) {
            throw new IllegalArgumentException(builder.error);
        }
        if (builder.root == null) {
            throw new IllegalArgumentException("no root element");
        }
        return builder.root;
    }

    /** The name of an element of SVG, with {@code ev:} for XML Events, or null for one of another namespace. */
    private static String svgName(XmlTag tag) {
        String namespace = tag.namespace();
        if (SVG.equals(namespace) || namespace == null && tag.prefix() == null) {
            return tag.localName();
        }
        return EVENTS.equals(namespace) ? "ev:" + tag.localName() : null;
    }

    /** The name of an attribute as the catalog has it: with {@code xlink:}, {@code xml:} or {@code ev:} for those namespaces. */
    private static String attributeName(XmlTag tag, int i) {
        String namespace = tag.attributeNamespace(i);
        String name = tag.attributeName(i);
        String local = name.substring(name.indexOf(':') + 1);
        if (XLINK.equals(namespace)) {
            return "xlink:" + local;
        }
        if (XML.equals(namespace)) {
            return "xml:" + local;
        }
        return EVENTS.equals(namespace) ? "ev:" + local : name;
    }

    /** Builds the model from the reader's events. */
    private final class Builder implements XmlHandler {

        private final String source;
        private final List<SvgElement<?>> open = new ArrayList<>();
        private SvgRoot root;
        private String error;
        /** Inside an element kept as source: how deep, and where it starts. */
        private int skipping;
        private int skipFrom;
        /** The default namespace that an element kept as source has from an element that is written without it. */
        private String skipNamespace;
        private int skipNameEnd;
        /** Text not yet added: it may go on in the next event. */
        private final StringBuilder text = new StringBuilder();

        Builder(String source) {
            this.source = source;
        }

        @Override
        public void startElement(XmlTag tag) {
            if (skipping > 0 || error != null) {
                skipping += skipping > 0 ? 1 : 0;
                return;
            }
            flush();
            String name = svgName(tag);
            SvgElement<?> element = name == null ? null : SvgElements.create(name);
            if (open.isEmpty()) {
                if (root != null || !(element instanceof SvgRoot)) {
                    fail(tag.from(), "the root is " + tag.name() + ", not svg");
                    return;
                }
                root = (SvgRoot) element;
            } else if (element == null) {
                skipping = 1;
                skipFrom = tag.from();
                String namespace = tag.namespace();
                boolean inherited = tag.prefix() == null && namespace != null && !namespace.equals(SVG)
                        && tag.attribute("xmlns") == null;
                skipNamespace = inherited ? namespace : null;
                skipNameEnd = tag.from() + 1 + tag.name().length();
                return;
            } else {
                open.get(open.size() - 1).add(element);
            }
            for (int i = 0; i < tag.specified(); i++) {
                String attribute = attributeName(tag, i);
                if (!attribute.equals("xmlns") || tag.attributeValue(i).equals(SVG)) {
                    attribute(element, attribute, tag.attributeValue(i));
                }
            }
            open.add(element);
        }

        private void attribute(SvgElement<?> element, String name, String text) {
            SvgAttribute<?> attribute = SvgAttributes.of(element.tag(), name);
            if (attribute == null) {
                element.attribute(name, text);
                return;
            }
            Object value = typed ? attribute.read(text) : null;
            if (value == null) {
                element.raw(attribute, text);
            } else {
                set(element, attribute, value);
            }
        }

        @Override
        public void endElement(int from, int to, String name) {
            if (skipping > 0) {
                if (--skipping == 0) {
                    String xml = source.substring(skipFrom, to);
                    if (skipNamespace != null) {
                        int at = skipNameEnd - skipFrom;
                        xml = xml.substring(0, at) + " xmlns=\"" + skipNamespace.replace("&", "&amp;").replace("\"", "&quot;")
                                + "\"" + xml.substring(at);
                    }
                    open.get(open.size() - 1).add(new SvgRawXml(lines(xml)));
                }
                return;
            }
            if (!open.isEmpty() && error == null) {
                flush();
                open.remove(open.size() - 1);
            }
        }

        @Override
        public void text(int from, int to, String characters) {
            if (isInside()) {
                text.append(characters);
            }
        }

        @Override
        public void cdata(int from, int to, String characters) {
            text(from, to, characters);
        }

        @Override
        public void comment(int from, int to, String comment) {
            source(from, to);
        }

        @Override
        public void instruction(int from, int to, String target, String data) {
            source(from, to);
        }

        private void source(int from, int to) {
            if (isInside()) {
                flush();
                open.get(open.size() - 1).add(new SvgRawXml(lines(source.substring(from, to))));
            }
        }

        private boolean isInside() {
            return skipping == 0 && error == null && !open.isEmpty();
        }

        @Override
        public void raw(int from, int to, String source, String why) {
            fail(from, why);
        }

        private void fail(int at, String why) {
            if (error == null) {
                int line = 1;
                int lineStart = 0;
                for (int i = 0; i < at; i++) {
                    if (source.charAt(i) == '\n') {
                        line++;
                        lineStart = i + 1;
                    }
                }
                error = why + " at line " + line + ", column " + (at - lineStart + 1);
            }
        }

        private void flush() {
            if (text.length() == 0) {
                return;
            }
            SvgElement<?> parent = open.get(open.size() - 1);
            String characters = text.toString();
            text.setLength(0);
            if (whiteSpace || !SvgNumbers.trim(characters).isEmpty() || showsText(parent.tag())) {
                parent.add(new SvgCharacters(characters));
            }
        }
    }

    /** With {@code \n} for each line end, as XML reads them. */
    private static String lines(String xml) {
        return xml.indexOf('\r') < 0 ? xml : xml.replace("\r\n", "\n").replace('\r', '\n');
    }

    private static boolean showsText(String tag) {
        return tag.equals("text") || tag.equals("tspan") || tag.equals("textPath") || tag.equals("textArea");
    }

    @SuppressWarnings("unchecked")
    private static <T> void set(SvgElement<?> element, SvgAttribute<T> attribute, Object value) {
        if (attribute.isLength() && value instanceof SvgLength length) {
            element.length((SvgAttribute<Double>) attribute, length);
        } else {
            element.set(attribute, (T) value);
        }
    }
}
