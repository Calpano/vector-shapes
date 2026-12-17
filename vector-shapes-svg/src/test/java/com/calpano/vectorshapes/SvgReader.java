package com.calpano.vectorshapes;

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
import com.ctc.wstx.api.WstxInputProperties;
import com.ctc.wstx.stax.WstxInputFactory;
import org.codehaus.stax2.XMLInputFactory2;
import org.codehaus.stax2.XMLStreamReader2;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import java.io.StringReader;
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
     */
    record Drawing(SvgRoot svg, String xml, int rootStart, int rootEnd, List<Attribute> attributes,
                   Map<String, Integer> unknown, Set<Syntax> syntax) {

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
    private static final XMLInputFactory FACTORY = factory();

    private final boolean typed;
    private final List<Attribute> attributes = new ArrayList<>();
    private final Map<String, Integer> unknown = new LinkedHashMap<>();
    private final Set<Syntax> syntax = EnumSet.noneOf(Syntax.class);
    private String xml;
    private XMLStreamReader2 in;

    private SvgReader(boolean typed) {
        this.typed = typed;
    }

    /** Reads attribute values into their Java types, as far as these can express them. */
    static Drawing typed(String text) throws XMLStreamException {
        return new SvgReader(true).read(text);
    }

    /** Leaves all attribute values the text they are. */
    static Drawing literal(String text) throws XMLStreamException {
        return new SvgReader(false).read(text);
    }

    private static XMLInputFactory factory() {
        WstxInputFactory factory = new WstxInputFactory();
        factory.setProperty(XMLInputFactory.IS_NAMESPACE_AWARE, false);
        factory.setProperty(XMLInputFactory.IS_COALESCING, false);
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        factory.setProperty(XMLInputFactory2.P_LAZY_PARSING, false);
        factory.setProperty(WstxInputProperties.P_MIN_TEXT_SEGMENT, Integer.MAX_VALUE);
        return factory;
    }

    /**
     * Reads a file's text.
     *
     * @throws XMLStreamException       if it is not well-formed
     * @throws IllegalArgumentException if its root is no svg element
     */
    private Drawing read(String text) throws XMLStreamException, IllegalArgumentException {
        String lines = text.replace("\r\n", "\n").replace('\r', '\n');
        String expanded = expandEntities(lines);
        xml = removePrefix(expanded);
        found(Syntax.LINE_ENDS, !lines.equals(text));
        found(Syntax.DECLARED_ENTITIES, !expanded.equals(lines));
        found(Syntax.PREFIX, !xml.equals(expanded));
        in = (XMLStreamReader2) FACTORY.createXMLStreamReader(new StringReader(xml));
        while (in.next() != XMLStreamConstants.START_ELEMENT) {
            continue;
        }
        if (!in.getLocalName().equals("svg")) {
            throw new IllegalArgumentException("the root is " + in.getLocalName());
        }
        int start = start();
        SvgRoot root = (SvgRoot) element();
        int end = end();
        while (in.hasNext()) {
            in.next();
        }
        found(Syntax.PROLOG, start > 0);
        found(Syntax.EPILOG, end < xml.length());
        return new Drawing(root, xml, start, end, attributes, unknown, syntax);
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

    private SvgElement<?> element() throws XMLStreamException {
        String tag = in.getLocalName();
        SvgElement<?> element = Elements.create(tag);
        for (int i = 0; i < in.getAttributeCount(); i++) {
            attributes.add(attribute(element, in.getAttributeLocalName(i), in.getAttributeValue(i)));
        }
        String startTag = slice();
        tagSyntax(startTag);
        while (true) {
            switch (in.next()) {
                case XMLStreamConstants.END_ELEMENT:
                    found(Syntax.EXPANDED_EMPTY, element.children().isEmpty() && !startTag.endsWith("/>"));
                    return element;
                case XMLStreamConstants.START_ELEMENT:
                    if (SvgSpec.tags(SvgProfile.EXTENDED).contains(in.getLocalName())) {
                        element.add(element());
                    } else {
                        unknown.merge(in.getLocalName(), 1, Integer::sum);
                        int start = start();
                        in.skipElement();
                        element.add(new SvgRawXml(xml.substring(start, end())));
                    }
                    break;
                case XMLStreamConstants.COMMENT:
                case XMLStreamConstants.PROCESSING_INSTRUCTION:
                    element.add(new SvgRawXml(slice()));
                    break;
                default:
                    SvgCharacters characters = element.add(new SvgCharacters(in.getText()));
                    boolean cdata = in.getEventType() == XMLStreamConstants.CDATA;
                    found(Syntax.CDATA, cdata);
                    found(Syntax.TEXT_ESCAPES, !cdata && !WRITER.write(characters).equals(slice()));
            }
        }
    }

    private void tagSyntax(String startTag) {
        Matcher tag = TAG.matcher(startTag);
        if (!tag.matches()) {
            throw new AssertionError("no start tag: " + startTag);
        }
        Matcher attribute = ATTRIBUTE.matcher(tag.group(1));
        for (int i = 0; attribute.find(); i++) {
            String quoted = attribute.group(3);
            found(Syntax.SINGLE_QUOTES, quoted.startsWith("'"));
            found(Syntax.TAG_LAYOUT, !attribute.group(1).equals(" ") || !attribute.group(2).equals("="));
            String written = WRITER.write(new SvgG().attribute("a", in.getAttributeValue(i)));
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

    /** The current event as it is in the file. */
    private String slice() throws XMLStreamException {
        return xml.substring(start(), end());
    }

    private int start() {
        return (int) in.getLocationInfo().getStartingCharOffset();
    }

    private int end() throws XMLStreamException {
        return (int) in.getLocationInfo().getEndingCharOffset();
    }

    private Attribute attribute(SvgElement<?> element, String name, String text) {
        SvgValues.Typed attribute = SvgValues.typed(element.tag(), name);
        if (attribute == null) {
            element.attribute(name, text);
            boolean namespace = name.equals("xmlns") || name.startsWith("xmlns:");
            return new Attribute(element.tag(), name, text, namespace ? Fate.NAMESPACE : Fate.UNKNOWN, null);
        }
        Object value = typed ? SvgValues.read(attribute, text) : null;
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
