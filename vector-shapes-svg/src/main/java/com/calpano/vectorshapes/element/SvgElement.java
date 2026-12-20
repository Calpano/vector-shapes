package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.attribute.SvgAttribute;
import com.calpano.vectorshapes.trait.ICoreAttributes;
import com.calpano.vectorshapes.value.SvgLength;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * An element with its attributes, in the order they were set, and its children.
 *
 * @param <S> the element's own class
 */
public abstract class SvgElement<S extends SvgElement<S>> extends SvgNode implements ICoreAttributes<S> {

    /** One set attribute: a typed value, raw text, or a length, with its value in user units if it has one. */
    private record Entry<T>(SvgAttribute<T> attribute, T value, String raw, SvgLength length) {

        Entry<T> copy() {
            return value == null ? this : new Entry<>(attribute, attribute.copy(value), null, length);
        }

        String toSvg(NumberFormat format) {
            if (length != null) {
                return length.toSvg(format);
            }
            return value == null ? raw : attribute.toSvg(value, format);
        }
    }

    private final String tag;
    private final Map<String, Entry<?>> attributes = new LinkedHashMap<>();
    private final List<SvgNode> children = new ArrayList<>();

    SvgElement(String tag) {
        this.tag = tag;
    }

    /** A new element of the same class. */
    abstract S create();

    /** The name of the element as it is written, {@code rect} for instance. */
    public String tag() {
        return tag;
    }

    @Override
    @SuppressWarnings("unchecked")
    public S self() {
        return (S) this;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(SvgAttribute<T> attribute) {
        Entry<?> entry = attributes.get(attribute.name());
        if (entry == null) {
            return null;
        }
        if (entry.value() == null && entry.length() == null && attribute.isText()) {
            return (T) entry.raw();
        }
        return entry.attribute() != attribute ? null : (T) entry.value();
    }

    @Override
    public <T> S set(SvgAttribute<T> attribute, T value) throws IllegalArgumentException {
        if (value == null) {
            return unset(attribute);
        }
        attributes.put(attribute.name(), new Entry<>(attribute, attribute.checked(value), null, null));
        return self();
    }

    @Override
    public S length(SvgAttribute<Double> attribute, SvgLength value) throws IllegalArgumentException {
        if (!attribute.isLength()) {
            throw new IllegalArgumentException("takes no unit: " + attribute);
        }
        if (value == null) {
            return unset(attribute);
        }
        attributes.put(attribute.name(), new Entry<>(attribute, value.userUnits(), null, value));
        return self();
    }

    @Override
    public SvgLength length(SvgAttribute<Double> attribute) {
        Entry<?> entry = attributes.get(attribute.name());
        if (entry == null || entry.attribute() != attribute) {
            return null;
        }
        Double number = get(attribute);
        return entry.length() != null || number == null ? entry.length() : SvgLength.user(number);
    }

    @Override
    public S raw(SvgAttribute<?> attribute, String text) {
        if (text == null) {
            return unset(attribute);
        }
        attributes.put(attribute.name(), new Entry<>(attribute, null, text, null));
        return self();
    }

    @Override
    public boolean has(SvgAttribute<?> attribute) {
        return attributes.containsKey(attribute.name());
    }

    @Override
    public S unset(SvgAttribute<?> attribute) {
        attributes.remove(attribute.name());
        return self();
    }

    /** Sets any attribute by name, such as {@code data-key} or {@code xmlns:my}; null removes it. */
    public S attribute(String name, String text) {
        return raw(SvgAttribute.text(name), text);
    }

    /**
     * The text of any attribute, or null if it is not set. A value that was read into its type is given as the model
     * writes it, with numbers in {@link NumberFormat#DEFAULT}: {@code 10.50} gives {@code 10.5}, {@code green} gives
     * {@code #008000}. The text of the file stays only for what the type cannot say, or if it was read with
     * {@code SvgParser.withTypedValues(false)}.
     */
    public String attribute(String name) {
        return attributeText(name, NumberFormat.DEFAULT);
    }

    /** The text of any attribute with its numbers in this format, or null if it is not set. */
    public String attributeText(String name, NumberFormat format) {
        Entry<?> entry = attributes.get(name);
        return entry == null ? null : entry.toSvg(format);
    }

    /**
     * The number and unit of any attribute whose value is one length, whether it was read into its type or kept as
     * text: {@code 123px}, {@code 5mm}, or {@code 5} in user units. Null if it is not set or is no single length, such
     * as {@code inherit} or a list. {@link SvgLength#userUnits} converts it.
     */
    public SvgLength lengthOf(String name) {
        Entry<?> entry = attributes.get(name);
        if (entry == null) {
            return null;
        }
        if (entry.length() != null) {
            return entry.length();
        }
        if (entry.value() instanceof SvgLength length) {
            return length;
        }
        if (entry.value() instanceof Double number) {
            return SvgLength.user(number);
        }
        if (entry.raw() == null) {
            return null;
        }
        try {
            return SvgLength.parse(entry.raw());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * The value of a property as this element sets it: from its {@code style} attribute if that declares it, else from
     * the attribute of that name, else null. {@code stroke} gives {@code #181818} for
     * {@code style="stroke:#181818;stroke-width:0.5"} and for {@code stroke="#181818"}. Within {@code style} the last
     * declaration wins and {@code !important} is dropped. Nothing is inherited from the parents.
     */
    public String styleOrAttribute(String name) {
        String style = attribute("style");
        String declared = style == null ? null : declaration(style, name);
        return declared != null ? declared : attribute(name);
    }

    /** The value of the last declaration of the property in a CSS declaration list, or null. */
    private static String declaration(String style, String name) {
        String found = null;
        int depth = 0;
        char quote = 0;
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < style.length(); i++) {
            char c = style.charAt(i);
            if (quote != 0) {
                current.append(c);
                if (c == '\\' && i + 1 < style.length()) {
                    current.append(style.charAt(++i));
                } else if (c == quote) {
                    quote = 0;
                }
            } else if (c == '/' && i + 1 < style.length() && style.charAt(i + 1) == '*') {
                int end = style.indexOf("*/", i + 2);
                i = end < 0 ? style.length() - 1 : end + 1;
            } else if (c == ';' && depth == 0) {
                String value = value(current.toString(), name);
                if (value != null) {
                    found = value;
                }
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
        String last = value(current.toString(), name);
        return last != null ? last : found;
    }

    /** The value of one declaration, {@code name: value}, if it declares that property; else null. */
    private static String value(String declaration, String name) {
        int colon = declaration.indexOf(':');
        if (colon < 0 || !declaration.substring(0, colon).trim().equalsIgnoreCase(name)) {
            return null;
        }
        String value = declaration.substring(colon + 1).trim();
        int bang = value.lastIndexOf('!');
        if (bang >= 0 && value.substring(bang + 1).trim().equalsIgnoreCase("important")) {
            value = value.substring(0, bang).trim();
        }
        return value;
    }

    /**
     * All characters in this element and the elements in it, in order, as they are kept: {@code A & B} for
     * {@code <text>A &amp; <tspan>B</tspan></text>}. White space is not collapsed; what is kept as source, such as
     * comments, is left out.
     */
    public String textContent() {
        StringBuilder b = new StringBuilder();
        textContent(this, b);
        return b.toString();
    }

    private static void textContent(SvgElement<?> element, StringBuilder b) {
        for (SvgNode node : element.children) {
            if (node instanceof SvgCharacters characters) {
                b.append(characters.characters());
            } else if (node instanceof SvgElement<?> child) {
                textContent(child, b);
            }
        }
    }

    /** The names of all set attributes, in the order they were first set. */
    public List<String> attributeNames() {
        return new ArrayList<>(attributes.keySet());
    }

    /** All child nodes, as a view that cannot be changed. */
    public List<SvgNode> children() {
        return Collections.unmodifiableList(children);
    }

    /** The child elements, without character data, as a new list. */
    public List<SvgElement<?>> childElements() {
        List<SvgElement<?>> result = new ArrayList<>();
        for (SvgNode child : children) {
            if (child instanceof SvgElement<?> element) {
                result.add(element);
            }
        }
        return result;
    }

    @Override
    public <N extends SvgNode> N add(N child) throws IllegalArgumentException {
        adopt(child);
        children.add(child);
        return child;
    }

    /**
     * Inserts a node at an index among the children, 0 being the first and so painted first.
     *
     * @throws IllegalArgumentException if the node contains this element
     */
    public <N extends SvgNode> N insert(int index, N child) throws IllegalArgumentException {
        if (index < 0 || index > children.size()) {
            throw new IndexOutOfBoundsException("index " + index + " among " + children.size() + " children");
        }
        if (index == children.size()) {
            return add(child);
        }
        return insertBefore(children.get(index), child);
    }

    /**
     * Inserts a node right before one of the children.
     *
     * @throws IllegalArgumentException if the node contains this element, or next is no child of it
     */
    public <N extends SvgNode> N insertBefore(SvgNode next, N child) throws IllegalArgumentException {
        if (next.parent() != this) {
            throw new IllegalArgumentException("not a child of this " + tag);
        }
        if (next == child) {
            return child;
        }
        adopt(child);
        children.add(children.indexOf(next), child);
        return child;
    }

    /** Detaches all children. */
    public S clear() {
        for (SvgNode child : children) {
            child.parent(null);
        }
        children.clear();
        return self();
    }

    private void adopt(SvgNode child) {
        for (SvgNode node = this; node != null; node = node.parent()) {
            if (node == child) {
                throw new IllegalArgumentException("an element cannot contain itself: " + tag);
            }
        }
        child.detach();
        child.parent(this);
    }

    void forget(SvgNode child) {
        children.remove(child);
    }

    /** Visits this element and all below it, parents before children. The tree must not be changed meanwhile. */
    public void visit(Consumer<SvgElement<?>> visitor) {
        visitor.accept(this);
        for (SvgNode child : children) {
            if (child instanceof SvgElement<?> element) {
                element.visit(visitor);
            }
        }
    }

    /** This element and all below it that match, in document order. The tree may be changed while using the list. */
    public List<SvgElement<?>> find(Predicate<SvgElement<?>> filter) {
        List<SvgElement<?>> result = new ArrayList<>();
        visit(element -> {
            if (filter.test(element)) {
                result.add(element);
            }
        });
        return result;
    }

    /** The first element with this {@code id} or {@code xml:id}, here or below, or null. */
    public SvgElement<?> findById(String id) {
        if (id.equals(id()) || id.equals(xmlId())) {
            return this;
        }
        for (SvgNode child : children) {
            if (child instanceof SvgElement<?> element) {
                SvgElement<?> found = element.findById(id);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Override
    public S copy() {
        S copy = create();
        SvgElement<S> target = copy;
        for (Map.Entry<String, Entry<?>> entry : attributes.entrySet()) {
            target.attributes.put(entry.getKey(), entry.getValue().copy());
        }
        for (SvgNode child : children) {
            target.add(child.copy());
        }
        return copy;
    }
}
