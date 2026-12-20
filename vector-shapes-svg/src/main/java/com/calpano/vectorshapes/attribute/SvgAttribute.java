package com.calpano.vectorshapes.attribute;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.value.IKeyword;
import com.calpano.vectorshapes.value.ISvgValue;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgNumbers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** An attribute name with the Java type of its values. {@link SvgAttributes} has all that the model knows. */
public final class SvgAttribute<T> {

    private enum Kind { NUMBER, LENGTH, NUMBERS, TEXT, TEXTS, FLAG, KEYWORD, KEYWORDS, PATH, VALUE }

    private final String name;
    private final Kind kind;
    private final String separator;
    /** The keywords that a keyword attribute may have, or null. */
    private final IKeyword[] keywords;
    /** Reads the value of a {@link Kind#VALUE}, or null. */
    private final Function<String, ?> parser;

    private SvgAttribute(String name, Kind kind, String separator) {
        this(name, kind, separator, null, null);
    }

    private SvgAttribute(String name, Kind kind, String separator, IKeyword[] keywords, Function<String, ?> parser) {
        this.name = name;
        this.kind = kind;
        this.separator = separator;
        this.keywords = keywords;
        this.parser = parser;
    }

    public static SvgAttribute<Double> number(String name) {
        return new SvgAttribute<>(name, Kind.NUMBER, null);
    }

    /** A number of user units, which may also be written with another unit, see {@code IElement.length}. */
    public static SvgAttribute<Double> length(String name) {
        return new SvgAttribute<>(name, Kind.LENGTH, null);
    }

    /** A list of numbers; an empty one is written as {@code none}. */
    public static SvgAttribute<List<Double>> numbers(String name, String separator) {
        return new SvgAttribute<>(name, Kind.NUMBERS, separator);
    }

    public static SvgAttribute<String> text(String name) {
        return new SvgAttribute<>(name, Kind.TEXT, null);
    }

    public static SvgAttribute<List<String>> texts(String name, String separator) {
        return new SvgAttribute<>(name, Kind.TEXTS, separator);
    }

    public static SvgAttribute<Boolean> flag(String name) {
        return new SvgAttribute<>(name, Kind.FLAG, null);
    }

    /** One of {@code values}, which {@link #read} knows by their {@link IKeyword#keyword}. */
    public static <K extends IKeyword> SvgAttribute<K> keyword(String name, K[] values) {
        return new SvgAttribute<>(name, Kind.KEYWORD, null, values, null);
    }

    public static <K extends IKeyword> SvgAttribute<List<K>> keywords(String name, String separator, K[] values) {
        return new SvgAttribute<>(name, Kind.KEYWORDS, separator, values, null);
    }

    /**
     * A value of its own type, which {@code parser} reads from the attribute's text, without white space around it.
     * The parser throws IllegalArgumentException for text it cannot read.
     */
    public static <V extends ISvgValue> SvgAttribute<V> value(String name, Function<String, V> parser) {
        return new SvgAttribute<>(name, Kind.VALUE, null, null, parser);
    }

    public static SvgAttribute<Path> path(String name) {
        return new SvgAttribute<>(name, Kind.PATH, null);
    }

    /** If its values are text as written, so that any text set as raw is its value too. */
    public boolean isText() {
        return kind == Kind.TEXT;
    }

    /** As it is written in SVG, with its prefix: {@code stroke-width}, {@code xlink:href}. */
    public String name() {
        return name;
    }

    /** Whether the value may have a unit. */
    public boolean isLength() {
        return kind == Kind.LENGTH;
    }

    /**
     * The value that attribute text stands for, or null where the type cannot express it, as with {@code inherit}.
     * Mostly a {@code T}; for a {@link #isLength length} with a unit, such as {@code 5mm}, an {@link SvgLength}, which
     * {@code IElement.length} takes.
     */
    public Object read(String text) {
        try {
            String trimmed = text.trim();
            switch (kind) {
                case TEXT:
                    return text;
                case NUMBER:
                    return SvgNumbers.isNumber(trimmed) ? Double.valueOf(trimmed) : null;
                case LENGTH:
                    return SvgNumbers.isNumber(trimmed) ? Double.valueOf(trimmed) : SvgLength.parse(trimmed);
                case FLAG:
                    return trimmed.equals("true") ? Boolean.TRUE : trimmed.equals("false") ? Boolean.FALSE : null;
                case KEYWORD:
                    return keyword(trimmed);
                case KEYWORDS:
                    List<IKeyword> found = new ArrayList<>();
                    for (String word : SvgNumbers.split(trimmed, (char) 0)) {
                        IKeyword keyword = keyword(word);
                        if (keyword == null) {
                            return null;
                        }
                        found.add(keyword);
                    }
                    return found.isEmpty() ? null : found;
                case NUMBERS:
                    if (trimmed.equals("none") && name.equals("stroke-dasharray")) {
                        return List.of();
                    }
                    List<Double> numbers = SvgNumbers.numbers(separator.equals(";") ? text.replace(';', ' ') : text);
                    return numbers.isEmpty() ? null : numbers;
                case TEXTS:
                    String between = separator.trim();
                    List<String> texts = SvgNumbers.split(trimmed, between.isEmpty() ? (char) 0 : between.charAt(0));
                    return trimmed.isEmpty() ? null : texts;
                case PATH:
                    return Path.of(trimmed);
                case VALUE:
                default:
                    return parser.apply(trimmed);
            }
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private IKeyword keyword(String text) {
        for (IKeyword keyword : keywords) {
            if (keyword.keyword().equals(text)) {
                return keyword;
            }
        }
        return null;
    }

    /** The value as attribute text, not yet XML-escaped. */
    @SuppressWarnings("unchecked")
    public String toSvg(T value, NumberFormat format) {
        switch (kind) {
            case NUMBER:
            case LENGTH:
                return format.format((Double) value);
            case NUMBERS:
                List<Double> numbers = (List<Double>) value;
                return numbers.isEmpty() ? "none" : format.format(numbers, separator);
            case TEXTS:
                return String.join(separator, (List<String>) value);
            case FLAG:
                return (Boolean) value ? "true" : "false";
            case KEYWORD:
                return ((IKeyword) value).keyword();
            case KEYWORDS:
                List<String> keywords = new ArrayList<>();
                for (IKeyword keyword : (List<IKeyword>) value) {
                    keywords.add(keyword.keyword());
                }
                return String.join(separator, keywords);
            case PATH:
                return ((Path) value).toText(format);
            case VALUE:
                return ((ISvgValue) value).toSvg(format);
            case TEXT:
            default:
                return (String) value;
        }
    }

    /**
     * The value as an element may store it: lists are copied, so that nobody else changes them.
     *
     * @throws IllegalArgumentException if it has a number that SVG cannot express
     */
    @SuppressWarnings("unchecked")
    public T checked(T value) throws IllegalArgumentException {
        switch (kind) {
            case NUMBER:
            case LENGTH:
                NumberFormat.check((Double) value);
                return value;
            case NUMBERS:
                for (double number : (List<Double>) value) {
                    NumberFormat.check(number);
                }
                return (T) List.copyOf((List<Double>) value);
            case TEXTS:
                return (T) List.copyOf((List<String>) value);
            case KEYWORDS:
                return (T) List.copyOf((List<IKeyword>) value);
            default:
                return value;
        }
    }

    /** An independent copy of a value of this attribute. */
    @SuppressWarnings("unchecked")
    public T copy(T value) {
        if (kind == Kind.PATH) {
            return (T) ((Path) value).copy();
        }
        return kind == Kind.VALUE ? (T) ((ISvgValue) value).copy() : value;
    }

    @Override
    public String toString() {
        return name;
    }
}
