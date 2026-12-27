package com.calpano.vectorshapes.spec;

import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.api.PathCommand;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgCharacters;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgFilter;
import com.calpano.vectorshapes.element.SvgNode;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.value.Keywords.BaseProfile;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgNumbers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Finds what Java's types do not prevent: attributes and children in the wrong place, duplicate ids, references to
 * nowhere, paths that do not start with a move, and what is not in the {@link SvgProfile}. Raw text and raw XML are
 * not looked into.
 */
public final class SvgValidator {

    private static final List<String> COLORED =
            List.of("color", "fill", "solid-color", "stop-color", "stroke", "viewport-fill");

    /** The inputs that a filter has without any step, including those that few browsers know. */
    private static final List<String> FILTER_INPUTS = List.of("SourceGraphic", "SourceAlpha", "BackgroundImage",
            "BackgroundAlpha", "FillPaint", "StrokePaint");

    private final List<SvgProblem> problems = new ArrayList<>();
    private final Set<String> ids = new HashSet<>();

    private final SvgProfile profile;

    private SvgValidator(SvgProfile profile) {
        this.profile = profile;
    }

    /**
     * All problems of an element and everything below it; empty if there are none. If the element says that it is
     * {@code tiny}, it is held to {@link SvgProfile#TINY}, else to {@link SvgProfile#EXTENDED}.
     */
    public static List<SvgProblem> validate(SvgElement<?> root) {
        boolean tiny = root.get(SvgAttributes.BASE_PROFILE) == BaseProfile.TINY;
        return validate(root, tiny ? SvgProfile.TINY : SvgProfile.EXTENDED);
    }

    /** All problems that an element and everything below it have in a profile; empty if there are none. */
    public static List<SvgProblem> validate(SvgElement<?> root, SvgProfile profile) {
        SvgValidator validator = new SvgValidator(profile);
        root.visit(validator::collectIds);
        root.visit(validator::check);
        return validator.problems;
    }

    private void problem(SvgElement<?> element, String message) {
        problems.add(new SvgProblem(element, message));
    }

    private void collectIds(SvgElement<?> element) {
        String id = element.id();
        String xmlId = element.xmlId();
        if (id != null && !ids.add(id)) {
            problem(element, "id is used more than once: " + id);
        }
        if (xmlId != null && !xmlId.equals(id) && !ids.add(xmlId)) {
            problem(element, "id is used more than once: " + xmlId);
        }
    }

    private void check(SvgElement<?> element) {
        Set<String> allowed = SvgSpec.attributes(profile, element.tag());
        if (allowed == null) {
            problem(element, "element is not in SVG Tiny");
            return;
        }
        for (String name : element.attributeNames()) {
            if (!allowed.contains(name) && !isForeign(name)) {
                problem(element, "attribute is not allowed here: " + name);
            }
            if (profile == SvgProfile.TINY && COLORED.contains(name) && element.attribute(name).contains("rgba(")) {
                problem(element, "colors with alpha are not in SVG Tiny: " + name);
            }
            if (profile == SvgProfile.TINY && COLORED.contains(name) && element.attribute(name).contains("var(")) {
                problem(element, "variables are not in SVG Tiny: " + name);
            }
            if (profile == SvgProfile.TINY && name.equals("font-weight") && element.get(SvgAttributes.FONT_WEIGHT) == null
                    && SvgNumbers.isNumber(element.attribute(name).trim())) {
                problem(element, "SVG Tiny has only the font weights 100, 200 … 900: " + element.attribute(name));
            }
            if (profile == SvgProfile.TINY && hasForbiddenUnit(element, name)) {
                problem(element, "this unit is not in SVG Tiny: " + name);
            }
            checkReference(element, name);
        }
        checkChildren(element);
        if (element instanceof SvgFilter filter) {
            checkInputs(filter);
        }
        checkPath(element, element.get(SvgAttributes.D));
        checkPath(element, element.get(SvgAttributes.PATH));
    }

    /** SVG Tiny has units only on the width and height of the drawing, and none that depend on the font. */
    private static boolean hasForbiddenUnit(SvgElement<?> element, String name) {
        SvgLength length = element.lengthOf(name);
        if (length == null || length.unit() == SvgLength.Unit.USER) {
            return false;
        }
        return !(element instanceof SvgRoot) || !(name.equals("width") || name.equals("height"))
                || length.unit() == SvgLength.Unit.EM || length.unit() == SvgLength.Unit.EX;
    }

    private static boolean isForeign(String name) {
        return name.startsWith("xmlns") || name.startsWith("data-") || name.indexOf(':') > 0
                && !name.startsWith("xlink:") && !name.startsWith("xml:") && !name.startsWith("ev:");
    }

    private void checkReference(SvgElement<?> element, String name) {
        if (name.startsWith("xmlns")) {
            return;
        }
        String text = element.attribute(name);
        String id = null;
        if (text.startsWith("url(#")) {
            int end = text.indexOf(')');
            id = text.substring(5, end < 0 ? text.length() : end);
        } else if (text.startsWith("#") && (name.equals("xlink:href") || name.equals("handler"))) {
            id = text.substring(1);
        } else if (element.tag().equals("ev:listener") && (name.equals("observer") || name.equals("target"))) {
            id = text;
        }
        if (id != null && !ids.contains(id)) {
            problem(element, name + " refers to an id that does not exist: " + id);
        }
    }

    private void checkChildren(SvgElement<?> element) {
        SvgElement<?> container = element;
        boolean inLink = false;
        boolean inSpan = false;
        while (container != null && SvgSpec.isTransparent(container.tag())) {
            inLink |= container.tag().equals("a");
            inSpan |= container.tag().equals("tspan");
            container = container.parent();
        }
        if (container == null) {
            return;
        }
        Set<String> allowed = SvgSpec.children(profile, container.tag());
        if (allowed == null) {
            return;
        }
        for (SvgNode child : element.children()) {
            if (child instanceof SvgElement<?> inner) {
                boolean known = SvgSpec.attributes(profile, inner.tag()) != null;
                if (known && !allowed.contains(inner.tag()) || inLink && inner.tag().equals("a")
                        || known && inSpan && inner.tag().equals("textPath")) {
                    problem(inner, "element is not allowed in " + element.tag());
                }
            } else if (child instanceof SvgCharacters text && !allowed.contains(SvgSpec.TEXT)
                    && !text.characters().trim().isEmpty()) {
                problem(element, "character data is not allowed here");
            }
        }
    }

    private void checkInputs(SvgFilter filter) {
        Set<String> results = new HashSet<>(FILTER_INPUTS);
        for (SvgElement<?> step : filter.childElements()) {
            checkInput(step, results);
            for (SvgElement<?> node : step.childElements()) {
                checkInput(node, results);
            }
            if (step.has(SvgAttributes.RESULT)) {
                results.add(step.attribute("result"));
            }
        }
    }

    private void checkInput(SvgElement<?> element, Set<String> results) {
        for (String name : List.of("in", "in2")) {
            String input = element.attribute(name);
            if (input != null && !results.contains(input)) {
                problem(element, name + " is no result of an earlier step: " + input);
            }
        }
    }

    private void checkPath(SvgElement<?> element, Path path) {
        if (path == null || path.commands().isEmpty()) {
            return;
        }
        if (path.commands().get(0).type() != PathCommand.Type.MOVE) {
            problem(element, "path data must start with a move");
        }
        if (profile == SvgProfile.TINY) {
            for (PathCommand command : path.commands()) {
                if (command.type() == PathCommand.Type.ARC) {
                    problem(element, "arcs are not in SVG Tiny");
                    return;
                }
            }
        }
    }
}
