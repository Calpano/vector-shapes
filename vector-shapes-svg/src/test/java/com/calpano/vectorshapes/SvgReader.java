package com.calpano.vectorshapes;

import com.calpano.portabletext.xml.XmlHandler;
import com.calpano.portabletext.xml.XmlReader;
import com.calpano.portabletext.xml.XmlTag;
import com.calpano.vectorshapes.attribute.SvgAttribute;
import com.calpano.vectorshapes.element.SvgCharacters;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgRawXml;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgSpec;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.write.SvgWriter;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads SVG into the model, for tests. White space is kept as character data, so that the layout of the file survives.
 * What the model has no class for becomes {@link SvgRawXml}: comments, and unknown elements with all they contain.
 */
final class SvgReader {

    /** How an attribute got into the model. */
    enum Fate {
        /** As a value of its Java type. */
        TYPED,
        /** As text, since the type cannot express the value. */
        TEXT,
        /** As text, since the model does not have this attribute on this element. */
        UNKNOWN,
        /** As text: the declaration of a namespace. */
        NAMESPACE
    }

    /** Ways of writing XML that mean the same as the writer's, and that the model does not keep. */
    enum Syntax {
        PROLOG("text before the root element: XML declaration, DOCTYPE, comments, byte order mark"),
        EPILOG("text after the root element, mostly a final line break"),
        LINE_ENDS("CR LF line ends"),
        DECLARED_ENTITIES("entities that the file declares"),
        PREFIX("a namespace prefix for the SVG elements, such as svg:rect"),
        SINGLE_QUOTES("single quotes around attribute values"),
        TAG_LAYOUT("other white space in a tag than one blank before each attribute"),
        EXPANDED_EMPTY("<a></a> for <a/>"),
        ATTRIBUTE_ESCAPES("other escapes or line breaks in attribute values"),
        TEXT_ESCAPES("other escapes in character data"),
        CDATA("CDATA sections");

        private final String meaning;

        Syntax(String meaning) {
            this.meaning = meaning;
        }

        String meaning() {
            return meaning;
        }
    }

    /** An attribute that was read. */
    record Attribute(String tag, String name, String text, Fate fate, SvgValues.Typed typed) {
    }

    /**
     * A drawing that was read.
     *
     * @param xml        the file's text, with line ends, entities of the DTD and a prefix of the SVG elements replaced
     * @param rootStart  where the root element starts in it
     * @param rootEnd    where it ends
     * @param attributes all attributes of elements that the model knows
     * @param unknown    how often each element occurs that the model does not know; their children are not counted
     * @param syntax     what the file writes in another way than the writer
     * @param problems   what the XML reader found not as XML has it, though it knew what was meant
     */
    record Drawing(SvgRoot svg, String xml, int rootStart, int rootEnd, List<Attribute> attributes,
                   Map<String, Integer> unknown, Set<Syntax> syntax, List<String> problems) {

        /** The root element as it is in the file. */
        String rootXml() {
            return xml.substring(rootStart, rootEnd);
        }
    }

    /** Adds nothing of its own. */
    static final SvgWriter WRITER = SvgWriter.COMPACT.withNamespaces(false);

    private static final Pattern DOCTYPE = Pattern.compile("<!DOCTYPE[^\\[>]*(\\[.*?]\\s*)?>", Pattern.DOTALL);
    private static final Pattern ENTITY = Pattern.compile("<!ENTITY\\s+([\\w.-]+)\\s+(?:\"([^\"]*)\"|'([^']*)')\\s*>");
    private static final Pattern PREFIXED_ROOT = Pattern.compile("<([\\w.-]+):svg\\s[^>]*?\\sxmlns:\\1\\s*=");
    private static final Pattern TAG = Pattern.compile("<[^\\s/>]+((?:\\s+[^\\s=]+\\s*=\\s*(?:\"[^\"]*\"|'[^']*'))*+)\\s*/?>");
    private static final Pattern ATTRIBUTE = Pattern.compile("(\\s+)[^\\s=]+(\\s*=\\s*)(\"[^\"]*\"|'[^']*')");

    private final boolean typed;
    private final List<Attribute> attributes = new ArrayList<>();
    private final Map<String, Integer> unknown = new LinkedHashMap<>();
    private final Set<Syntax> syntax = EnumSet.noneOf(Syntax.class);
    private final List<String> problems = new ArrayList<>();
    private String xml;

    private SvgReader(boolean typed) {
        this.typed = typed;
    }

    /** Reads attribute values into their Java types, as far as these can express them. */
    static Drawing typed(String text) {
        return new SvgReader(true).read(text);
    }

    /** Leaves all attribute values the text they are. */
    static Drawing literal(String text) {
        return new SvgReader(false).read(text);
    }

    /**
     * Reads a file's text.
     *
     * @throws IllegalArgumentException if it is not well-formed, or its root is no svg element
     */
    private Drawing read(String text) throws IllegalArgumentException {
        String lines = text.replace("\r\n", "\n").replace('\r', '\n');
        String expanded = expandEntities(lines);
        xml = removePrefix(expanded);
        found(Syntax.LINE_ENDS, !lines.equals(text));
        found(Syntax.DECLARED_ENTITIES, !expanded.equals(lines));
        found(Syntax.PREFIX, !xml.equals(expanded));
        Builder builder = new Builder();
        XmlReader.read(xml, builder);
        if (builder.error != null) {
            throw new IllegalArgumentException(builder.error);
        }
        if (builder.root == null) {
            throw new IllegalArgumentException("no root element");
        }
        found(Syntax.PROLOG, builder.rootStart > 0);
        found(Syntax.EPILOG, builder.rootEnd < xml.length());
        return new Drawing(builder.root, xml, builder.rootStart, builder.rootEnd, attributes, unknown, syntax, problems);
    }

    /** Puts the text of the entities that the file itself declares in place of them. Others are none of SVG's. */
    private static String expandEntities(String xml) {
        Matcher doctype = DOCTYPE.matcher(xml);
        if (!doctype.find() || doctype.group(1) == null) {
            return xml;
        }
        String body = xml.substring(doctype.end());
        Matcher entity = ENTITY.matcher(doctype.group(1));
        while (entity.find()) {
            body = body.replace("&" + entity.group(1) + ";", entity.group(2) == null ? entity.group(3) : entity.group(2));
        }
        return xml.substring(0, doctype.end()) + body;
    }

    /** Makes SVG the default namespace, if the root element has a prefix. */
    private static String removePrefix(String xml) {
        Matcher root = PREFIXED_ROOT.matcher(xml);
        if (!root.find()) {
            return xml;
        }
        String prefix = root.group(1);
        return xml.replace("<" + prefix + ":", "<").replace("</" + prefix + ":", "</").replace("xmlns:" + prefix, "xmlns");
    }

    /** Builds the model from the reader's events. What the model does not know is kept as its source. */
    private final class Builder implements XmlHandler {

        private final List<SvgElement<?>> open = new ArrayList<>();
        /** Elements written with a start and an end tag. */
        private final List<SvgElement<?>> expandable = new ArrayList<>();
        private SvgRoot root;
        private int rootStart;
        private int rootEnd;
        private String error;
        /** Inside an unknown element: how deep, and where it starts. */
        private int skipping;
        private int skipFrom;
        /** Text not yet added: it may continue in the next event. */
        private final StringBuilder text = new StringBuilder();
        private int textFrom = -1;
        private int textTo;

        @Override
        public void startElement(XmlTag tag) {
            if (skipping > 0) {
                skipping++;
                return;
            }
            flush();
            String name = tag.name();
            if (open.isEmpty()) {
                if (root != null || !name.equals("svg")) {
                    error = "the root is " + name;
                    return;
                }
                rootStart = tag.from();
            } else if (!SvgSpec.tags(SvgProfile.EXTENDED).contains(name)) {
                unknown.merge(name, 1, Integer::sum);
                skipping = 1;
                skipFrom = tag.from();
                return;
            }
            SvgElement<?> element = Elements.create(name);
            for (int i = 0; i < tag.specified(); i++) {
                attributes.add(attribute(element, tag.attributeName(i), tag.attributeValue(i)));
            }
            tagSyntax(tag, xml.substring(tag.from(), tag.to()));
            if (open.isEmpty()) {
                root = (SvgRoot) element;
            } else {
                open.get(open.size() - 1).add(element);
            }
            open.add(element);
            if (!tag.empty()) {
                expandable.add(element);
            }
        }

        @Override
        public void endElement(int from, int to, String name) {
            if (skipping > 0) {
                if (--skipping == 0) {
                    open.get(open.size() - 1).add(new SvgRawXml(xml.substring(skipFrom, to)));
                }
                return;
            }
            flush();
            if (open.isEmpty()) {
                return;
            }
            SvgElement<?> element = open.remove(open.size() - 1);
            found(Syntax.EXPANDED_EMPTY, element.children().isEmpty() && expandable.contains(element));
            if (open.isEmpty()) {
                rootEnd = to;
            }
        }

        @Override
        public void text(int from, int to, String characters) {
            if (skipping > 0 || open.isEmpty()) {
                return;
            }
            if (textFrom < 0) {
                textFrom = from;
            }
            text.append(characters);
            textTo = to;
        }

        @Override
        public void cdata(int from, int to, String characters) {
            if (skipping > 0 || open.isEmpty()) {
                return;
            }
            flush();
            open.get(open.size() - 1).add(new SvgCharacters(characters));
            found(Syntax.CDATA, true);
        }

        @Override
        public void comment(int from, int to, String comment) {
            markup(from, to);
        }

        @Override
        public void instruction(int from, int to, String target, String data) {
            markup(from, to);
        }

        private void markup(int from, int to) {
            if (skipping > 0 || open.isEmpty()) {
                return;
            }
            flush();
            open.get(open.size() - 1).add(new SvgRawXml(xml.substring(from, to)));
        }

        @Override
        public void raw(int from, int to, String source, String why) {
            fail(from, why);
        }

        @Override
        public void problem(int from, int to, String message) {
            problems.add(message);
        }

        private void fail(int at, String why) {
            if (error == null) {
                error = why + " at " + at + ": " + xml.substring(at, Math.min(xml.length(), at + 40));
            }
        }

        private void flush() {
            if (textFrom < 0) {
                return;
            }
            SvgCharacters characters = open.get(open.size() - 1).add(new SvgCharacters(text.toString()));
            found(Syntax.TEXT_ESCAPES, !WRITER.write(characters).equals(xml.substring(textFrom, textTo)));
            text.setLength(0);
            textFrom = -1;
        }
    }

    private void tagSyntax(XmlTag xmlTag, String startTag) {
        Matcher tag = TAG.matcher(startTag);
        if (!tag.matches()) {
            throw new AssertionError("no start tag: " + startTag);
        }
        Matcher attribute = ATTRIBUTE.matcher(tag.group(1));
        for (int i = 0; attribute.find(); i++) {
            String quoted = attribute.group(3);
            found(Syntax.SINGLE_QUOTES, quoted.startsWith("'"));
            found(Syntax.TAG_LAYOUT, !attribute.group(1).equals(" ") || !attribute.group(2).equals("="));
            String written = WRITER.write(new SvgG().attribute("a", xmlTag.attributeValue(i)));
            found(Syntax.ATTRIBUTE_ESCAPES,
                    !written.equals("<g a=\"" + quoted.substring(1, quoted.length() - 1) + "\"/>"));
        }
        found(Syntax.TAG_LAYOUT, Character.isWhitespace(startTag.charAt(startTag.length() - (startTag.endsWith("/>") ? 3 : 2))));
    }

    private void found(Syntax difference, boolean is) {
        if (is) {
            syntax.add(difference);
        }
    }

    private Attribute attribute(SvgElement<?> element, String name, String text) {
        SvgValues.Typed attribute = SvgValues.typed(element.tag(), name);
        if (attribute == null) {
            element.attribute(name, text);
            boolean namespace = name.equals("xmlns") || name.startsWith("xmlns:");
            return new Attribute(element.tag(), name, text, namespace ? Fate.NAMESPACE : Fate.UNKNOWN, null);
        }
        Object value = typed ? attribute.attribute().read(text) : null;
        if (value == null) {
            element.raw(attribute.attribute(), text);
            return new Attribute(element.tag(), name, text, Fate.TEXT, attribute);
        }
        set(element, attribute.attribute(), value);
        return new Attribute(element.tag(), name, text, Fate.TYPED, attribute);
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
