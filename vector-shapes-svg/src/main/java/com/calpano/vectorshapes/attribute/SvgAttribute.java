package com.calpano.vectorshapes.attribute;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.value.IKeyword;
import com.calpano.vectorshapes.value.ISvgValue;

import java.util.ArrayList;
import java.util.List;

/** An attribute name with the Java type of its values. {@link SvgAttributes} has all that the model knows. */
public final class SvgAttribute<T> {

    private enum Kind { NUMBER, LENGTH, NUMBERS, TEXT, TEXTS, FLAG, KEYWORD, KEYWORDS, PATH, VALUE }

    private final String name;
    private final Kind kind;
    private final String separator;

    private SvgAttribute(String name, Kind kind, String separator) {
        this.name = name;
        this.kind = kind;
        this.separator = separator;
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

    public static <K extends IKeyword> SvgAttribute<K> keyword(String name) {
        return new SvgAttribute<>(name, Kind.KEYWORD, null);
    }

    public static <K extends IKeyword> SvgAttribute<List<K>> keywords(String name, String separator) {
        return new SvgAttribute<>(name, Kind.KEYWORDS, separator);
    }

    public static <V extends ISvgValue> SvgAttribute<V> value(String name) {
        return new SvgAttribute<>(name, Kind.VALUE, null);
    }

    public static SvgAttribute<Path> path(String name) {
        return new SvgAttribute<>(name, Kind.PATH, null);
    }

    /** As it is written in SVG, with its prefix: {@code stroke-width}, {@code xlink:href}. */
    public String name() {
        return name;
    }

    /** Whether the value may have a unit. */
    public boolean isLength() {
        return kind == Kind.LENGTH;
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
