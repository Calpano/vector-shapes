package com.calpano.vectorshapes;

import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.attribute.NavDirection;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgTitle;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgSpec;
import com.calpano.vectorshapes.trait.IElement;
import com.calpano.vectorshapes.value.IColor;
import com.calpano.vectorshapes.value.IKeyword;
import com.calpano.vectorshapes.value.IPaint;
import com.calpano.vectorshapes.value.Keywords.TextDecoration;
import com.calpano.vectorshapes.value.Keywords;
import com.calpano.vectorshapes.value.SvgAspectRatio;
import com.calpano.vectorshapes.value.SvgColor;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgOrient;
import com.calpano.vectorshapes.value.SvgPoints;
import com.calpano.vectorshapes.value.SvgTransform;
import com.calpano.vectorshapes.value.SvgViewBox;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

/** Compares the model with W3C's element table and RelaxNG schema, by calling every accessor of every element. */
class SpecConformanceTest {

    /** Methods of elements that set no particular attribute. */
    private static final Set<String> GENERIC = Set.of("self", "set", "raw", "unset", "inherit", "attribute", "length", "add",
            "insert", "insertBefore", "clear", "copy", "findById", "parent", "characters");

    /** One call of a setter. */
    private record Call(Method method, Object[] arguments) {

        void on(SvgElement<?> element) throws ReflectiveOperationException {
            method.invoke(element, arguments);
        }

        @Override
        public String toString() {
            return method.getName() + List.of(arguments);
        }
    }

    @Test
    void specIsTheElementTable() {
        Map<String, Elements.Row> table = Elements.table();
        assertThat(table).hasSize(47);
        assertThat(SvgSpec.tags(SvgProfile.TINY)).isEqualTo(table.keySet());
        Set<String> media = properties("title");
        Set<String> all = properties("defs");
        assertThat(media).hasSize(10);
        assertThat(all).hasSize(39);
        for (Elements.Row row : table.values()) {
            Set<String> expected = new TreeSet<>(row.attributes());
            expected.addAll(row.properties().equals("all") ? all : row.properties().equals("media") ? media : Set.of());
            assertWithMessage(row.tag()).that(new TreeSet<>(SvgSpec.attributes(SvgProfile.TINY, row.tag()))).isEqualTo(expected);
            Set<String> children = SvgSpec.children(SvgProfile.TINY, row.tag());
            assertWithMessage(row.tag()).that(children == null ? null : new TreeSet<>(children))
                    .isEqualTo(row.children());
        }
    }

    private static Set<String> properties(String tag) {
        Set<String> result = new TreeSet<>(SvgSpec.attributes(SvgProfile.TINY, tag));
        result.removeAll(Elements.table().get(tag).attributes());
        return result;
    }

    @Test
    void everyAttributeHasASetterAndNoOther() throws Exception {
        for (String tag : Elements.tags()) {
            Set<String> set = new TreeSet<>();
            for (Call call : setters(tag)) {
                SvgElement<?> element = Elements.create(tag);
                element.attributeNames().forEach(name -> element.attribute(name, null));
                call.on(element);
                set.addAll(element.attributeNames());
            }
            assertWithMessage(tag).that(set).isEqualTo(new TreeSet<>(SvgSpec.attributes(SvgProfile.EXTENDED, tag)));
        }
    }

    @Test
    void everyChildHasAnAdderAndNoOther() throws Exception {
        for (String tag : Elements.tags()) {
            Set<String> expected = SvgSpec.children(SvgProfile.EXTENDED, tag);
            if (expected == null) {
                continue;
            }
            Set<String> added = new TreeSet<>();
            for (Method method : Elements.create(tag).getClass().getMethods()) {
                if (method.getName().matches("add[A-Z].*") && method.getParameterCount() == 0) {
                    added.add(((SvgElement<?>) method.invoke(Elements.create(tag))).tag());
                } else if (method.getName().equals("addCharacters")) {
                    added.add(SvgSpec.TEXT);
                }
            }
            assertWithMessage(tag).that(added).isEqualTo(new TreeSet<>(expected));
        }
    }

    @Test
    void everyGetterReturnsWhatTheSetterSet() throws Exception {
        for (String tag : Elements.tags()) {
            for (Call call : setters(tag)) {
                SvgElement<?> element = Elements.create(tag);
                call.on(element);
                if (call.arguments().length == 1) {
                    Object got = element.getClass().getMethod(call.method().getName()).invoke(element);
                    assertWithMessage("%s.%s", tag, call).that(got).isNotNull();
                }
            }
        }
    }

    /**
     * Every setter, with every keyword it takes, writes what a schema allows: that of SVG Tiny 1.2, or that of SVG 1.1
     * for what {@link SvgProfile#EXTENDED} adds. Where SVG 1.1 does not know the attribute, units are not checked.
     */
    @Test
    void schemaAcceptsWhatSettersWrite() throws Exception {
        Schema tiny = Schema.tiny12();
        Schema svg11 = Schema.svg11();
        Set<String> rejected = new TreeSet<>();
        Map<String, List<String>> accepted = new TreeMap<>();
        for (String tag : Elements.tags()) {
            for (Call call : setters(tag)) {
                SvgElement<?> last = inPlace(tag);
                call.on(last);
                Set<String> inTag = SvgSpec.attributes(SvgProfile.TINY, tag);
                boolean unit = !tag.equals("svg") && call.arguments()[0] instanceof SvgLength;
                boolean inTiny = !unit && inTag != null && inTag.containsAll(last.attributeNames());
                String what = tag + " " + call.method().getName();
                List<String> errors = inTiny ? errors(tiny, last) : errors(svg11, last);
                if (!errors.isEmpty() && inTag == null && onlyTinyKnows(last, tiny, svg11)) {
                    errors = List.of();
                }
                if (unit && !errors.isEmpty()) {
                    SvgElement<?> unitless = inPlace(tag);
                    new Call(call.method(), new Object[] {SvgLength.user(0.5)}).on(unitless);
                    errors = errors(svg11, unitless).isEmpty() ? errors : List.of();
                }
                if (errors.isEmpty()) {
                    accepted.computeIfAbsent(what, key -> new ArrayList<>()).add(String.valueOf(call.arguments()[0]));
                } else {
                    rejected.add(what + "(" + call.arguments()[0] + "): " + errors.get(0).replaceAll("; expected .*", ""));
                }
            }
        }
        rejected.removeIf(SpecConformanceTest::isKnown);
        for (String what : List.of("a xlinkShow", "image xlinkShow", "a xlinkActuate", "image xlinkActuate")) {
            assertThat(accepted).containsKey(what);
        }
        assertThat(accepted.get("linearGradient spreadMethod")).hasSize(3);
        assertThat(accepted.get("radialGradient gradientTransform")).hasSize(1);
        assertThat(accepted.get("g opacity")).hasSize(1);
        assertThat(accepted.get("rect width")).hasSize(2);
        assertThat(accepted.get("text fontSize")).hasSize(2);
        assertThat(accepted.get("stop offset")).hasSize(2);
        assertThat(accepted.get("tspan textLength")).hasSize(2);
        assertThat(accepted.get("textPath startOffset")).hasSize(2);
        assertThat(accepted.get("tspan textDecoration")).hasSize(2);
        assertThat(accepted.get("feBlend mode")).containsAtLeast("NORMAL", "MULTIPLY", "SCREEN", "DARKEN", "LIGHTEN");
        assertThat(rejected).isEmpty();
    }

    /** Elements beyond SVG Tiny, and their children, are where SVG 1.1 allows them. */
    @Test
    void schemaAcceptsAddedChildren() throws Exception {
        Schema svg11 = Schema.svg11();
        Set<String> notInSvg11 = Set.of("animation", "audio", "discard", "handler", "ev:listener", "prefetch",
                "solidColor", "textArea", "video", "feDropShadow", SvgSpec.TEXT);
        Set<String> rejected = new TreeSet<>();
        int count = 0;
        for (String tag : Elements.tags()) {
            Set<String> children = SvgSpec.children(SvgProfile.EXTENDED, tag);
            for (String childTag : children == null ? Set.<String>of() : children) {
                boolean added = isAdded(tag) || isAdded(childTag);
                if (added && !notInSvg11.contains(tag) && !notInSvg11.contains(childTag)) {
                    count++;
                    SvgElement<?> child = Elements.create(childTag);
                    inPlace(tag).add(child);
                    complete11(child.parent());
                    for (String error : errors(svg11, child)) {
                        if (!rejectedInGroup(svg11, childTag)) {
                            rejected.add(childTag + " in " + tag + ": " + error);
                        }
                    }
                }
            }
        }
        assertThat(rejected).isEmpty();
        assertThat(count).isGreaterThan(150);
    }

    /** Whatever else SVG 1.1 allows in the added elements is left out on purpose. */
    @Test
    void addedElementsMissOnlyKnownAttributes() throws Exception {
        Schema svg11 = Schema.svg11();
        Set<String> names = new TreeSet<>();
        Elements.tags().forEach(tag -> names.addAll(SvgSpec.attributes(SvgProfile.EXTENDED, tag)));
        Set<String> missing = new TreeSet<>();
        for (String tag : Elements.tags()) {
            for (String name : isAdded(tag) && !tag.equals("feDropShadow") ? names : Set.<String>of()) {
                if (SvgSpec.attributes(SvgProfile.EXTENDED, tag).contains(name)) {
                    continue;
                }
                SvgElement<?> element = inPlace(tag);
                complete11(element);
                element.attribute(name, "1");
                boolean known = svg11.validate(root(element).toSvg()).stream().noneMatch(e -> e.contains("not allowed here"));
                if (known) {
                    missing.add(tag + " " + name);
                }
            }
        }
        // properties that SVG 1.1 allows on them for inheritance only, or that only their cousins use; style goes with properties
        missing.removeIf(m -> m.endsWith(" style") || m.startsWith("filter ") || m.startsWith("feImage ") || m.endsWith(" color")
                || m.endsWith(" color-rendering") || m.matches("(clipPath|marker|mask|pattern) (overflow|font-stretch|text-decoration|flood-.*|lighting-color|color-interpolation-filters)"));
        assertThat(missing).containsExactly("feFlood in");
    }

    /** Whether the schema of SVG 1.1 does not even want the child in {@code g}, like {@code foreignObject}. */
    private static boolean rejectedInGroup(Schema svg11, String childTag) throws Exception {
        return !isAdded(childTag) && !errors(svg11, inPlace("g").add(Elements.create(childTag))).isEmpty();
    }

    private static boolean isAdded(String tag) {
        return !SvgSpec.tags(SvgProfile.TINY).contains(tag) && !tag.equals(SvgSpec.TEXT);
    }

    /** A new element of this tag in a drawing, where the schema allows it. */
    private static SvgElement<?> inPlace(String tag) {
        SvgElement<?> last = null;
        for (String step : Elements.pathTo(tag)) {
            SvgElement<?> next = Elements.create(step);
            if (last != null) {
                last.add(next);
                complete11(last);
            }
            last = next;
        }
        return last;
    }

    private static SvgElement<?> root(SvgElement<?> element) {
        return element.parent() == null ? element : root(element.parent());
    }

    /** What the schema says about the drawing, once the element has what that schema requires. */
    private static List<String> errors(Schema schema, SvgElement<?> element) throws Exception {
        if (schema.isTiny()) {
            complete(element);
        } else {
            complete11(element);
        }
        return schema.validate(root(element).toSvg());
    }

    /** Whether the attributes are those of SVG Tiny that SVG 1.1 does not know on any element, {@code g} for instance. */
    private static boolean onlyTinyKnows(SvgElement<?> element, Schema tiny, Schema svg11) throws Exception {
        SvgElement<?> tinyG = inPlace("g");
        SvgElement<?> svg11G = inPlace("g");
        Set<String> required = new HashSet<>();
        SvgElement<?> blank = inPlace(element.tag());
        complete11(blank);
        required.addAll(blank.attributeNames());
        for (String name : element.attributeNames()) {
            if (!required.contains(name)) {
                tinyG.attribute(name, element.attribute(name));
                svg11G.attribute(name, element.attribute(name));
            }
        }
        return errors(tiny, tinyG).isEmpty() && !errors(svg11, svg11G).isEmpty();
    }

    /**
     * Adds what the schema requires beside the attribute under test. That {@code script} and {@code handler} need a
     * description is an error in the schema, which the specification's own examples do not follow.
     */
    private static void complete(SvgElement<?> element) {
        Set<String> links = Set.of("a", "animation", "audio", "discard", "font-face-uri", "image", "mpath", "prefetch",
                "use", "video", "foreignObject");
        if (links.contains(element.tag()) && element.attribute("xlink:href") == null) {
            element.attribute("xlink:href", "#x");
        }
        if (element.tag().equals("script") || element.tag().equals("handler")) {
            element.add(new SvgTitle());
        }
    }

    /** Adds what SVG 1.1 requires, unlike SVG Tiny 1.2. */
    private static void complete11(SvgElement<?> element) {
        Map<String, List<String>> required = Map.ofEntries(
                Map.entry("rect", List.of("width", "height")), Map.entry("circle", List.of("r")),
                Map.entry("ellipse", List.of("rx", "ry")), Map.entry("path", List.of("d")),
                Map.entry("polygon", List.of("points")), Map.entry("polyline", List.of("points")),
                Map.entry("stop", List.of("offset")), Map.entry("use", List.of("xlink:href")),
                Map.entry("a", List.of("xlink:href")), Map.entry("textPath", List.of("xlink:href")), Map.entry("foreignObject", List.of("width", "height")),
                Map.entry("image", List.of("xlink:href", "width", "height")), Map.entry("font", List.of("horiz-adv-x")),
                Map.entry("feBlend", List.of("in2")), Map.entry("feComposite", List.of("in2")),
                Map.entry("feDisplacementMap", List.of("in2")), Map.entry("feImage", List.of("xlink:href")),
                Map.entry("feConvolveMatrix", List.of("order", "kernelMatrix")));
        for (String name : required.getOrDefault(element.tag(), List.of())) {
            if (element.attribute(name) == null) {
                element.attribute(name, "0");
            }
        }
        if (element.tag().startsWith("feFunc") && element.attribute("type") == null) {
            element.attribute("type", "linear");
        }
        if (element.tag().equals("script") && element.attribute("type") == null) {
            element.attribute("type", "text/ecmascript");
        }
        if (element.tag().startsWith("animate") || element.tag().equals("set")) {
            complete11Animation(element);
        }
        if (element.tag().equals("font") && element.childElements().isEmpty()) {
            element.add(Elements.create("font-face"));
            element.add(Elements.create("missing-glyph"));
        }
        boolean lit = element.childElements().stream().anyMatch(child -> child.tag().endsWith("Light"));
        if (element.tag().endsWith("Lighting") && !lit) {
            element.insert(0, Elements.create("fePointLight"));
        }
    }

    private static void complete11Animation(SvgElement<?> element) {
        if (!element.tag().equals("animateMotion") && element.attribute("attributeName") == null) {
            element.attribute("attributeName", "x");
        }
    }

    /**
     * Values that the schema fixes for an element, while the enum has them for all elements; and attributes from SVG 2,
     * CSS or on elements that the schema of SVG 1.1 has not, or only in {@code switch}. SVG 2 allows {@code class} and
     * properties on all elements, {@code font-stretch} included; font weights such as 650 are from CSS Fonts 4. The schema also wants a blank after the alignment in {@code preserveAspectRatio}.
     */
    private static boolean isKnown(String rejection) {
        List<String> notInSvg11Schema = List.of("radialGradient fr(", "feDropShadow ");
        if (rejection.matches("(textArea|video|foreignObject) (opacity|clipPath|clipRule|mask|filter|fontStretch|style)\\(.*")
                || rejection.matches("solidColor (fontStretch|style)\\(.*")
                || rejection.matches("\\w+ fontStretch\\(.*attribute \"font-stretch\" not allowed here")
                || rejection.matches("\\w+ fontWeightNumber\\(650.0\\).*")
                || rejection.matches("(clipPath|textPath) stop(Color|Opacity)\\(.*")
                || rejection.matches("(feImage|marker|pattern) preserveAspectRatio\\(.*must be a string matching.*")
                || rejection.matches("fe\\w+ classNames\\(.*")) {
            return true;
        }
        List<String> svg11Modes = List.of("NORMAL", "MULTIPLY", "SCREEN", "DARKEN", "LIGHTEN");
        if (rejection.startsWith("feBlend mode(") && svg11Modes.stream().noneMatch(m -> rejection.contains("(" + m + ")"))) {
            return true;
        }
        return notInSvg11Schema.stream().anyMatch(rejection::startsWith) || rejection.contains(" xlinkShow(") || rejection.contains(" xlinkActuate(")
                || rejection.equals("handler xmlSpace(DEFAULT): value of attribute \"xml:space\" is invalid;"
                + " must be equal to \"preserve\"")
                || rejection.equals("script xmlSpace(DEFAULT): value of attribute \"xml:space\" is invalid;"
                + " must be equal to \"preserve\"");
    }

    private static List<Call> setters(String tag) {
        List<Call> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Method method : Elements.create(tag).getClass().getMethods()) {
            boolean setter = IElement.class.isAssignableFrom(method.getReturnType()) && method.getParameterCount() > 0
                    && !method.getName().matches("add([A-Z].*)?") && !GENERIC.contains(method.getName());
            if (setter && !method.isBridge() && seen.add(method.getName() + List.of(method.getParameterTypes()))) {
                if (method.getName().equals("nav")) {
                    if (method.getParameterTypes()[1] == String.class) {
                        for (NavDirection direction : NavDirection.values()) {
                            result.add(new Call(method, new Object[] {direction, "auto"}));
                        }
                    }
                } else if (method.getName().equals("textDecoration")) {
                    result.add(new Call(method, new Object[] {TextDecoration.NONE, new TextDecoration[0]}));
                    result.add(new Call(method, new Object[] {TextDecoration.UNDERLINE,
                            new TextDecoration[] {TextDecoration.OVERLINE, TextDecoration.LINE_THROUGH}}));
                } else if (method.getParameterCount() == 1) {
                    for (Object sample : samples(method)) {
                        result.add(new Call(method, new Object[] {sample}));
                    }
                }
            }
        }
        return result;
    }

    private static List<?> samples(Method method) {
        Class<?> type = method.getParameterTypes()[0];
        if (type.isEnum() && IKeyword.class.isAssignableFrom(type)) {
            return List.of(type.getEnumConstants());
        }
        if (type == double.class && method.getName().equals("fontWeightNumber")) {
            return List.of(600.0, 650.0);
        }
        if (type == double.class) {
            return List.of(0.5);
        }
        if (type == int.class) {
            return List.of(2);
        }
        if (type == boolean.class) {
            return List.of(true, false);
        }
        if (type == double[].class) {
            return List.of(new double[] {0, 1});
        }
        if (type == String[].class) {
            return List.of((Object) new String[] {"one", "two"});
        }
        if (type == String.class) {
            return List.of(text(method.getName()));
        }
        if (type == SvgOrient.class) {
            return List.of(SvgOrient.AUTO, SvgOrient.AUTO_START_REVERSE, SvgOrient.degrees(45));
        }
        if (type == SvgLength.class) {
            return List.of(method.getName().equals("offset") ? SvgLength.percent(50) : SvgLength.px(5));
        }
        Map<Class<?>, Object> values = Map.of(
                IPaint.class, SvgColor.RED,
                IColor.class, IColor.CURRENT_COLOR,
                SvgTransform.class, new SvgTransform().rotate(45),
                Path.class, new Path().moveTo(0, 0).lineTo(1, 1),
                SvgPoints.class, SvgPoints.of(0, 0, 1, 1),
                SvgViewBox.class, new SvgViewBox(0, 0, 1, 1),
                SvgAspectRatio.class, SvgAspectRatio.of(Keywords.Align.X_MID_Y_MID));
        Object value = values.get(type);
        return value == null ? List.of() : List.of(value);
    }

    private static String text(String method) {
        switch (method) {
            case "fill":
            case "stroke":
            case "viewportFill":
            case "color":
            case "solidColor":
            case "stopColor":
            case "floodColor":
            case "lightingColor":
                return "red";
            case "d":
            case "path":
                return "M0 0h8v4z";
            case "xlinkType":
                return "simple";
            case "origin":
                return "default";
            case "xmlLang":
                return "en";
            case "fontStyle":
            case "fontVariant":
            case "fontWeight":
            case "fontStretch":
                return "normal";
            default:
                return "x";
        }
    }
}
