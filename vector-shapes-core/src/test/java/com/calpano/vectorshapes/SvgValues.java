package com.calpano.vectorshapes;

import com.calpano.vectorshapes.attribute.SvgAttribute;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgSpec;
import com.calpano.vectorshapes.value.IColor;
import com.calpano.vectorshapes.value.IKeyword;
import com.calpano.vectorshapes.value.IPaint;
import com.calpano.vectorshapes.value.Keywords.Align;
import com.calpano.vectorshapes.value.SvgAspectRatio;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgOrient;
import com.calpano.vectorshapes.value.SvgPathCommand;
import com.calpano.vectorshapes.value.SvgPathData;
import com.calpano.vectorshapes.value.SvgPoints;
import com.calpano.vectorshapes.value.SvgTransform;
import com.calpano.vectorshapes.value.SvgViewBox;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads attribute text into the model's types. */
final class SvgValues {

    /** An attribute of the catalog, and the Java type of its values. */
    record Typed(String constant, SvgAttribute<?> attribute, Type type) {

        /** The type's simple name, for reports. */
        String typeName() {
            if (type instanceof ParameterizedType list) {
                return "List of " + ((Class<?>) list.getActualTypeArguments()[0]).getSimpleName();
            }
            return isKeyword() ? "keyword" : ((Class<?>) type).getSimpleName();
        }

        boolean isKeyword() {
            return type instanceof Class<?> c && c.isEnum();
        }
    }

    private static final String NUMBER = "[+-]?(?:[0-9]+\\.?[0-9]*|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?";
    private static final Pattern NUMBER_PATTERN = Pattern.compile(NUMBER);
    private static final Pattern LENGTH = Pattern.compile("(" + NUMBER + ")(px|in|cm|mm|pt|pc|%|)");
    private static final Pattern SEPARATOR = Pattern.compile("[ \t\n\r]*,?[ \t\n\r]*");
    private static final Pattern STEP = Pattern.compile("[ \t\n\r,]*([a-zA-Z]+)[ \t\n\r]*\\(([^()]*)\\)[ \t\n\r]*");
    private static final Map<String, Set<Integer>> STEPS = Map.of("matrix", Set.of(6), "translate", Set.of(1, 2),
            "scale", Set.of(1, 2), "rotate", Set.of(1, 3), "skewX", Set.of(1), "skewY", Set.of(1));
    private static final Set<String> TIMED = Set.of("animate", "animateColor", "animateMotion", "animateTransform",
            "set", "animation", "audio", "video");

    /** By constant name in {@link SvgAttributes}. */
    private static final Map<String, Typed> CONSTANTS = new HashMap<>();
    private static final Map<String, List<Typed>> BY_NAME = new HashMap<>();

    static {
        try {
            for (Field field : SvgAttributes.class.getFields()) {
                if (field.getType() == SvgAttribute.class) {
                    Type type = ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
                    Typed typed = new Typed(field.getName(), (SvgAttribute<?>) field.get(null), type);
                    CONSTANTS.put(field.getName(), typed);
                    BY_NAME.computeIfAbsent(typed.attribute().name(), n -> new ArrayList<>()).add(typed);
                }
            }
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    private SvgValues() {
    }

    /** The attribute of the catalog that an element of this tag uses under this name, or null if it has none. */
    static Typed typed(String tag, String name) {
        if (!SvgSpec.attributes(SvgProfile.EXTENDED, tag).contains(name)) {
            return null;
        }
        List<Typed> candidates = BY_NAME.getOrDefault(name, List.of());
        if (candidates.size() > 1) {
            return CONSTANTS.get(constant(tag, name));
        }
        return candidates.isEmpty() ? null : candidates.get(0);
    }

    private static String constant(String tag, String name) {
        switch (name) {
            case "fill":
                return TIMED.contains(tag) ? "TIMING_FILL" : "FILL";
            case "font-style":
            case "font-variant":
            case "font-weight":
                return (tag.equals("font-face") ? "FACE_" : "") + name.toUpperCase().replace('-', '_');
            case "width":
            case "height":
                return (tag.equals("svg") ? "ROOT_" : "") + name.toUpperCase();
            case "operator":
                return tag.equals("feMorphology") ? "MORPHOLOGY_OPERATOR" : "COMPOSITE_OPERATOR";
            case "rotate":
                return tag.equals("animateMotion") ? "MOTION_ROTATE" : "ROTATE";
            case "values":
                return tag.equals("feColorMatrix") ? "COLOR_MATRIX_VALUES" : "VALUES";
            case "x":
            case "y":
                return name.toUpperCase() + (tag.equals("text") ? "_LIST" : "");
            case "type":
                if (tag.startsWith("feFunc")) {
                    return "TRANSFER_TYPE";
                }
                return switch (tag) {
                    case "animateTransform" -> "TRANSFORM_TYPE";
                    case "feColorMatrix" -> "COLOR_MATRIX_TYPE";
                    case "feTurbulence" -> "TURBULENCE_TYPE";
                    default -> "TYPE";
                };
            default:
                throw new AssertionError("the catalog has several " + name);
        }
    }

    /** The value that the text stands for, or null if the type cannot express it, as with {@code inherit}. */
    static Object read(Typed typed, String text) {
        try {
            return typed.type() instanceof ParameterizedType list
                    ? readList(typed, list.getActualTypeArguments()[0] == Double.class, text)
                    : readOne((Class<?>) typed.type(), text.trim(), text);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Object readOne(Class<?> type, String text, String untrimmed) {
        if (type == String.class) {
            return untrimmed;
        }
        if (type == Double.class) {
            return NUMBER_PATTERN.matcher(text).matches() ? Double.valueOf(text) : null;
        }
        if (type == Boolean.class) {
            return text.equals("true") ? Boolean.TRUE : text.equals("false") ? Boolean.FALSE : null;
        }
        if (type.isEnum()) {
            return keyword(type, text);
        }
        if (type == IPaint.class) {
            return IPaint.of(text);
        }
        if (type == IColor.class) {
            return IColor.of(text);
        }
        if (type == SvgLength.class) {
            Matcher m = LENGTH.matcher(text);
            return m.matches()
                    ? new SvgLength(Double.parseDouble(m.group(1)), (SvgLength.Unit) keyword(SvgLength.Unit.class, m.group(2)))
                    : null;
        }
        if (type == SvgViewBox.class) {
            List<Double> n = numbers(text);
            return n.size() == 4 ? new SvgViewBox(n.get(0), n.get(1), n.get(2), n.get(3)) : null;
        }
        if (type == SvgPoints.class) {
            return SvgPoints.of(numbers(text).stream().mapToDouble(Double::doubleValue).toArray());
        }
        if (type == SvgOrient.class) {
            return switch (text) {
                case "auto" -> SvgOrient.AUTO;
                case "auto-start-reverse" -> SvgOrient.AUTO_START_REVERSE;
                default -> NUMBER_PATTERN.matcher(text).matches() ? SvgOrient.degrees(Double.parseDouble(text)) : null;
            };
        }
        if (type == SvgAspectRatio.class) {
            return aspectRatio(text);
        }
        if (type == SvgTransform.class) {
            return transform(text);
        }
        if (type == SvgPathData.class) {
            return path(text);
        }
        throw new AssertionError("no reader for " + type);
    }

    private static Object readList(Typed typed, boolean ofNumbers, String text) {
        if (ofNumbers) {
            if (text.trim().equals("none") && typed.attribute() == SvgAttributes.STROKE_DASHARRAY) {
                return List.of();
            }
            boolean semicolons = typed.attribute() == SvgAttributes.KEY_TIMES || typed.attribute() == SvgAttributes.KEY_POINTS;
            List<Double> numbers = numbers(semicolons ? text.replace(';', ' ') : text);
            return numbers.isEmpty() ? null : numbers;
        }
        boolean spaces = typed.attribute() == SvgAttributes.CLASS || typed.attribute().name().startsWith("required")
                && typed.attribute() != SvgAttributes.REQUIRED_FONTS;
        String separator = spaces ? "\\s+" : typed.attribute() == SvgAttributes.VALUES ? "\\s*;\\s*" : "\\s*,\\s*";
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : Arrays.asList(trimmed.split(separator));
    }

    private static Object keyword(Class<?> type, String text) {
        for (Object constant : type.getEnumConstants()) {
            if (((IKeyword) constant).keyword().equals(text)) {
                return constant;
            }
        }
        return null;
    }

    private static SvgAspectRatio aspectRatio(String text) {
        List<String> words = new ArrayList<>(List.of(text.split("\\s+")));
        boolean defer = words.remove("defer");
        if (words.size() == 2 && words.get(1).equals("meet")) {
            words.remove(1);
        }
        Object align = words.size() == 1 ? keyword(Align.class, words.get(0)) : null;
        return align == null ? null : new SvgAspectRatio(defer, (Align) align);
    }

    /** Numbers with white space, one comma, or nothing between them where that is clear, as in {@code 1-2}. */
    private static List<Double> numbers(String text) {
        Scanner scanner = new Scanner(text.trim());
        List<Double> result = new ArrayList<>();
        while (!scanner.atEnd()) {
            if (!result.isEmpty()) {
                scanner.separator();
            }
            result.add(scanner.number());
        }
        return result;
    }

    private static SvgTransform transform(String text) {
        SvgTransform result = new SvgTransform();
        Matcher m = STEP.matcher(text);
        int at = 0;
        while (at < text.length()) {
            if (!m.find(at) || m.start() != at) {
                return null;
            }
            List<Double> arguments = numbers(m.group(2));
            if (!STEPS.getOrDefault(m.group(1), Set.of()).contains(arguments.size())) {
                return null;
            }
            result.steps().add(new SvgTransform.Step(m.group(1), arguments));
            at = m.end();
        }
        return result.steps().isEmpty() ? null : result;
    }

    private static SvgPathData path(String text) {
        SvgPathData result = new SvgPathData();
        Scanner scanner = new Scanner(text);
        scanner.space();
        while (!scanner.atEnd()) {
            char letter = scanner.letter();
            SvgPathCommand.Type type = type(Character.toUpperCase(letter));
            boolean relative = Character.isLowerCase(letter);
            if (result.commands().isEmpty() && type != SvgPathCommand.Type.MOVE) {
                throw new IllegalArgumentException("a path must start with a move");
            }
            do {
                List<Double> arguments = new ArrayList<>();
                for (int i = 0; i < type.argumentCount(); i++) {
                    scanner.separator();
                    boolean flag = type == SvgPathCommand.Type.ARC && (i == 3 || i == 4);
                    arguments.add(flag ? scanner.flag() : scanner.number());
                }
                result.commands().add(new SvgPathCommand(type, relative, arguments));
                type = type == SvgPathCommand.Type.MOVE ? SvgPathCommand.Type.LINE : type;
                scanner.space();
            } while (type != SvgPathCommand.Type.CLOSE && !scanner.atEnd() && !scanner.atLetter());
        }
        return result.commands().isEmpty() ? null : result;
    }

    private static SvgPathCommand.Type type(char letter) {
        for (SvgPathCommand.Type type : SvgPathCommand.Type.values()) {
            if (type.letter().charAt(0) == letter) {
                return type;
            }
        }
        throw new IllegalArgumentException("no path command: " + letter);
    }

    /** Takes a text apart from left to right. Every method throws IllegalArgumentException if its part is not there. */
    private static final class Scanner {

        private final String text;
        private final Matcher number;
        private final Matcher separator;
        private int at;

        Scanner(String text) {
            this.text = text;
            this.number = NUMBER_PATTERN.matcher(text);
            this.separator = SEPARATOR.matcher(text);
        }

        boolean atEnd() {
            return at == text.length();
        }

        boolean atLetter() {
            return Character.isLetter(text.charAt(at));
        }

        void space() {
            while (!atEnd() && " \t\n\r".indexOf(text.charAt(at)) >= 0) {
                at++;
            }
        }

        void separator() {
            separator.find(at);
            at = separator.end();
        }

        char letter() {
            return text.charAt(at++);
        }

        double flag() {
            if (atEnd() || text.charAt(at) != '0' && text.charAt(at) != '1') {
                throw new IllegalArgumentException("no flag at " + at);
            }
            return text.charAt(at++) - '0';
        }

        double number() {
            number.region(at, text.length());
            if (!number.lookingAt()) {
                throw new IllegalArgumentException("no number at " + at);
            }
            at = number.end();
            return Double.parseDouble(number.group());
        }
    }
}
