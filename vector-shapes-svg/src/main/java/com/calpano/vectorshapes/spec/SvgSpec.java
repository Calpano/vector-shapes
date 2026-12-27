package com.calpano.vectorshapes.spec;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Which attributes and children each element may have. For SVG Tiny 1.2 this is the specification's
 * <a href="https://www.w3.org/TR/SVGTiny12/elementTable.html">element table</a>.
 */
public final class SvgSpec {

    private static final String CORE = "about class content datatype id property rel resource rev role typeof"
            + " xml:base xml:id xml:lang xml:space ";
    private static final String CONDITIONAL =
            "requiredExtensions requiredFeatures requiredFonts requiredFormats systemLanguage ";
    private static final String FOCUS = "focusHighlight focusable nav-down nav-down-left nav-down-right nav-left"
            + " nav-next nav-prev nav-right nav-up nav-up-left nav-up-right ";
    private static final String LINK =
            "xlink:actuate xlink:arcrole xlink:href xlink:role xlink:show xlink:title xlink:type ";
    private static final String EXTERNAL = "externalResourcesRequired ";
    private static final String TIMING = "begin dur end fill max min repeatCount repeatDur restart ";
    private static final String SYNC = "syncBehavior syncMaster syncTolerance ";
    private static final String BOX = "x y width height ";
    private static final String MEDIA = "audio-level buffered-rendering display image-rendering pointer-events"
            + " shape-rendering text-rendering viewport-fill viewport-fill-opacity visibility ";
    private static final String PROPERTIES = MEDIA + "color color-rendering direction display-align fill fill-opacity"
            + " fill-rule font-family font-size font-style font-variant font-weight line-increment solid-color"
            + " solid-opacity stop-color stop-opacity stroke stroke-dasharray stroke-dashoffset stroke-linecap"
            + " stroke-linejoin stroke-miterlimit stroke-opacity stroke-width text-align text-anchor unicode-bidi"
            + " vector-effect ";
    /** Properties beyond SVG Tiny, and CSS in {@code style}, on all elements with {@link #PROPERTIES}. */
    private static final String MORE_PROPERTIES = "font-stretch style ";
    private static final String SHAPE = CORE + CONDITIONAL + FOCUS + PROPERTIES + "transform ";
    private static final String ANIMATION =
            CORE + CONDITIONAL + LINK + TIMING + "accumulate additive by calcMode from keySplines keyTimes to values ";
    private static final String TARGET = "attributeName attributeType ";
    private static final String MEDIUM = CORE + CONDITIONAL + LINK + EXTERNAL + MEDIA + TIMING + SYNC;

    private static final String DESCRIPTION = "desc metadata switch title ";
    private static final String DESCRIBED_AND_HANDLED = DESCRIPTION + "handler ";
    private static final String ANIMATED =
            DESCRIPTION + "animate animateColor animateMotion animateTransform discard set ";
    private static final String GRAPHIC = ANIMATED + "handler ";
    private static final String GROUP = GRAPHIC + "a animation audio circle defs ellipse font font-face foreignObject"
            + " g image line linearGradient ev:listener path polygon polyline prefetch radialGradient rect script"
            + " solidColor text textArea use video ";

    /** Elements with properties that are not painted themselves. */
    private static final List<String> PAINTS = List.of("linearGradient", "radialGradient", "stop", "solidColor");

    private static final String REGION = "x y width height ";
    private static final String EFFECTS = "opacity clip-path clip-rule mask filter ";
    private static final String MARKERS = "marker-start marker-mid marker-end ";
    private static final String FIT = "viewBox preserveAspectRatio overflow ";
    private static final String PRIMITIVE = CORE + REGION + "result color-interpolation-filters ";
    private static final String LIGHTING = PRIMITIVE + "in lighting-color surfaceScale kernelUnitLength ";
    private static final String DOCUMENTED = "desc metadata title ";
    private static final String ANIMATED_ATTRIBUTES = "animate set ";
    private static final String LIGHTS = ANIMATED_ATTRIBUTES + "feDistantLight fePointLight feSpotLight ";
    private static final String EFFECT_ELEMENTS = "clipPath filter marker mask pattern ";

    /** Stands for character data among the children. */
    public static final String TEXT = "#text";

    private static final Map<String, Set<String>> ATTRIBUTES = new HashMap<>();
    private static final Map<String, Set<String>> EXTENDED_ATTRIBUTES = new HashMap<>();
    private static final Map<String, Set<String>> CHILDREN = new HashMap<>();
    private static final Map<String, Set<String>> EXTENDED_CHILDREN = new HashMap<>();

    static {
        transparent("a", SHAPE + LINK + EXTERNAL + "target");
        transparent("switch", SHAPE + EXTERNAL);
        transparent("tspan", CORE + CONDITIONAL + FOCUS + PROPERTIES);

        element("svg", CORE + EXTERNAL + FOCUS + PROPERTIES + "baseProfile contentScriptType height playbackOrder"
                + " preserveAspectRatio snapshotTime syncBehaviorDefault syncToleranceDefault timelineBegin version"
                + " viewBox width zoomAndPan", GROUP);
        element("g", SHAPE + EXTERNAL, GROUP);
        element("defs", CORE + PROPERTIES, GROUP);
        element("use", SHAPE + LINK + EXTERNAL + "x y", GRAPHIC);
        element("foreignObject", SHAPE + LINK + EXTERNAL + BOX, DESCRIPTION + "svg");

        element("rect", SHAPE + BOX + "rx ry", GRAPHIC);
        element("circle", SHAPE + "cx cy r", GRAPHIC);
        element("ellipse", SHAPE + "cx cy rx ry", GRAPHIC);
        element("line", SHAPE + "x1 y1 x2 y2", GRAPHIC);
        element("polyline", SHAPE + "points", GRAPHIC);
        element("polygon", SHAPE + "points", GRAPHIC);
        element("path", SHAPE + "d pathLength", GRAPHIC);

        element("text", SHAPE + "editable rotate x y", GRAPHIC + "a tspan " + TEXT);
        element("textArea", SHAPE + BOX + "editable", GRAPHIC + "a tbreak tspan " + TEXT);
        element("tbreak", CORE + CONDITIONAL, "");

        element("linearGradient", CORE + PROPERTIES + "gradientUnits x1 y1 x2 y2", ANIMATED + "stop");
        element("radialGradient", CORE + PROPERTIES + "gradientUnits cx cy r", ANIMATED + "stop");
        element("stop", CORE + PROPERTIES + "offset", ANIMATED);
        element("solidColor", CORE + PROPERTIES, GRAPHIC);

        element("title", CORE + CONDITIONAL + MEDIA, TEXT);
        element("desc", CORE + CONDITIONAL + MEDIA, TEXT);
        element("metadata", CORE + CONDITIONAL + MEDIA, TEXT);

        element("image", CORE + CONDITIONAL + FOCUS + LINK + EXTERNAL + MEDIA + BOX
                + "opacity preserveAspectRatio transform type", GRAPHIC);
        element("animation", MEDIUM + FOCUS + BOX + "initialVisibility preserveAspectRatio transform", GRAPHIC);
        element("audio", MEDIUM + "type", GRAPHIC);
        element("video", MEDIUM + FOCUS + BOX
                + "initialVisibility overlay preserveAspectRatio transform transformBehavior type", GRAPHIC);

        element("animate", ANIMATION + TARGET, DESCRIBED_AND_HANDLED);
        element("animateColor", ANIMATION + TARGET, DESCRIBED_AND_HANDLED);
        element("animateTransform", ANIMATION + TARGET + "type", DESCRIBED_AND_HANDLED);
        element("animateMotion", ANIMATION + "keyPoints origin path rotate", DESCRIBED_AND_HANDLED + "mpath");
        element("mpath", CORE + LINK, DESCRIPTION);
        element("set", CORE + CONDITIONAL + LINK + TIMING + TARGET + "to", DESCRIBED_AND_HANDLED);
        element("discard", CORE + CONDITIONAL + LINK + "begin", DESCRIBED_AND_HANDLED);

        element("handler", CORE + LINK + EXTERNAL + "ev:event type", DESCRIPTION + TEXT);
        element("script", CORE + LINK + EXTERNAL + "type", DESCRIPTION + TEXT);
        element("ev:listener", CORE + "defaultAction event handler observer phase propagate target", "");
        element("prefetch", CORE + LINK + "bandwidth mediaCharacterEncoding mediaContentEncodings mediaSize mediaTime",
                DESCRIPTION);

        element("font", CORE + EXTERNAL + "horiz-adv-x horiz-origin-x",
                DESCRIPTION + "font-face glyph hkern missing-glyph");
        element("font-face", CORE + EXTERNAL + "accent-height alphabetic ascent bbox cap-height descent font-family"
                + " font-stretch font-style font-variant font-weight hanging ideographic mathematical"
                + " overline-position overline-thickness panose-1 slope stemh stemv strikethrough-position"
                + " strikethrough-thickness underline-position underline-thickness unicode-range units-per-em widths"
                + " x-height", DESCRIPTION + "font-face-src");
        element("font-face-src", CORE, DESCRIPTION + "font-face-uri");
        element("font-face-uri", CORE + LINK + EXTERNAL, DESCRIPTION);
        element("glyph", CORE + "arabic-form d glyph-name horiz-adv-x lang unicode", DESCRIPTION);
        element("missing-glyph", CORE + "d horiz-adv-x", DESCRIPTION);
        element("hkern", CORE + "g1 g2 k u1 u2", DESCRIPTION);

        for (Map.Entry<String, Set<String>> entry : ATTRIBUTES.entrySet()) {
            boolean styled = entry.getValue().contains("fill-rule");
            boolean painted = styled && !PAINTS.contains(entry.getKey());
            extend(entry.getKey(), (styled ? MORE_PROPERTIES : "") + (painted ? EFFECTS : ""));
        }
        extend("image", EFFECTS);
        extend("video", EFFECTS);
        for (String tag : List.of("svg", "g", "a", "switch", "defs", "use", "line", "polyline", "polygon", "path")) {
            extend(tag, EFFECTS + MARKERS);
        }
        String layout = EFFECTS + "dx dy textLength lengthAdjust text-decoration ";
        extend("text", layout);
        extend("tspan", layout + "x y rotate");
        extend("linearGradient", LINK + "gradientTransform spreadMethod");
        extend("radialGradient", LINK + "gradientTransform spreadMethod fx fy fr");

        EXTENDED_CHILDREN.putAll(CHILDREN);
        for (String tag : List.of("svg", "g", "defs")) {
            EXTENDED_CHILDREN.put(tag, words(GROUP + EFFECT_ELEMENTS));
        }
        EXTENDED_CHILDREN.put("text", words(GRAPHIC + "a textPath tspan " + TEXT));
        added("textPath", CORE + CONDITIONAL + LINK + EXTERNAL + PROPERTIES + MORE_PROPERTIES + EFFECTS
                + "startOffset textLength lengthAdjust text-decoration", DOCUMENTED + ANIMATED_ATTRIBUTES + "a tspan " + TEXT);
        effects();
    }

    private static void effects() {
        added("clipPath", CORE + CONDITIONAL + EXTERNAL + PROPERTIES + MORE_PROPERTIES + EFFECTS + "transform clipPathUnits",
                DOCUMENTED + "animate animateColor animateMotion animateTransform discard set"
                        + " circle ellipse line path polygon polyline rect text use");
        added("mask", CORE + CONDITIONAL + EXTERNAL + PROPERTIES + MORE_PROPERTIES + EFFECTS + MARKERS + REGION
                + "maskUnits maskContentUnits", GROUP + EFFECT_ELEMENTS);
        added("pattern", CORE + CONDITIONAL + EXTERNAL + LINK + PROPERTIES + MORE_PROPERTIES + EFFECTS + MARKERS + REGION + FIT
                + "patternUnits patternContentUnits patternTransform", GROUP + EFFECT_ELEMENTS);
        added("marker", CORE + EXTERNAL + PROPERTIES + MORE_PROPERTIES + EFFECTS + MARKERS + FIT
                + "refX refY markerWidth markerHeight markerUnits orient", GROUP + EFFECT_ELEMENTS);

        added("filter", CORE + EXTERNAL + REGION + "color-interpolation-filters filterUnits primitiveUnits",
                DOCUMENTED + ANIMATED_ATTRIBUTES + "feBlend feColorMatrix feComponentTransfer feComposite"
                        + " feConvolveMatrix feDiffuseLighting feDisplacementMap feDropShadow feFlood feGaussianBlur"
                        + " feImage feMerge feMorphology feOffset feSpecularLighting feTile feTurbulence");
        added("feBlend", PRIMITIVE + "in in2 mode", ANIMATED_ATTRIBUTES);
        added("feColorMatrix", PRIMITIVE + "in type values", ANIMATED_ATTRIBUTES);
        added("feComponentTransfer", PRIMITIVE + "in", "feFuncR feFuncG feFuncB feFuncA");
        added("feComposite", PRIMITIVE + "in in2 operator k1 k2 k3 k4", ANIMATED_ATTRIBUTES);
        added("feConvolveMatrix", PRIMITIVE + "in order kernelMatrix divisor bias targetX targetY edgeMode"
                + " kernelUnitLength preserveAlpha", ANIMATED_ATTRIBUTES);
        added("feDiffuseLighting", LIGHTING + "diffuseConstant", LIGHTS);
        added("feDisplacementMap", PRIMITIVE + "in in2 scale xChannelSelector yChannelSelector", ANIMATED_ATTRIBUTES);
        added("feDropShadow", PRIMITIVE + "in dx dy stdDeviation flood-color flood-opacity", ANIMATED_ATTRIBUTES);
        added("feFlood", PRIMITIVE + "flood-color flood-opacity", ANIMATED_ATTRIBUTES);
        added("feGaussianBlur", PRIMITIVE + "in stdDeviation", ANIMATED_ATTRIBUTES);
        added("feImage", PRIMITIVE + LINK + EXTERNAL + "preserveAspectRatio", ANIMATED_ATTRIBUTES);
        added("feMerge", PRIMITIVE, "feMergeNode");
        added("feMergeNode", CORE + "in", ANIMATED_ATTRIBUTES);
        added("feMorphology", PRIMITIVE + "in operator radius", ANIMATED_ATTRIBUTES);
        added("feOffset", PRIMITIVE + "in dx dy", ANIMATED_ATTRIBUTES);
        added("feSpecularLighting", LIGHTING + "specularConstant specularExponent", LIGHTS);
        added("feTile", PRIMITIVE + "in", ANIMATED_ATTRIBUTES);
        added("feTurbulence", PRIMITIVE + "type baseFrequency numOctaves seed stitchTiles", ANIMATED_ATTRIBUTES);
        added("feDistantLight", CORE + "azimuth elevation", ANIMATED_ATTRIBUTES);
        added("fePointLight", CORE + "x y z", ANIMATED_ATTRIBUTES);
        added("feSpotLight", CORE + "x y z pointsAtX pointsAtY pointsAtZ specularExponent limitingConeAngle",
                ANIMATED_ATTRIBUTES);
        for (String channel : List.of("R", "G", "B", "A")) {
            added("feFunc" + channel, CORE + "type tableValues slope intercept amplitude exponent offset",
                    ANIMATED_ATTRIBUTES);
        }
    }

    private SvgSpec() {
    }

    private static void element(String tag, String attributes, String children) {
        ATTRIBUTES.put(tag, words(attributes));
        CHILDREN.put(tag, words(children));
    }

    private static void transparent(String tag, String attributes) {
        ATTRIBUTES.put(tag, words(attributes));
    }

    /** An element that SVG Tiny does not have. */
    private static void added(String tag, String attributes, String children) {
        EXTENDED_ATTRIBUTES.put(tag, words(attributes));
        EXTENDED_CHILDREN.put(tag, words(children));
    }

    private static void extend(String tag, String attributes) {
        Set<String> all = new LinkedHashSet<>(EXTENDED_ATTRIBUTES.getOrDefault(tag, ATTRIBUTES.get(tag)));
        all.addAll(words(attributes));
        EXTENDED_ATTRIBUTES.put(tag, Collections.unmodifiableSet(all));
    }

    private static Set<String> words(String text) {
        Collection<String> words = text.isEmpty() ? Collections.emptyList() : Arrays.asList(text.split(" "));
        return Collections.unmodifiableSet(new LinkedHashSet<>(words));
    }

    /** The tags of all elements in a profile. The one from XML Events is {@code ev:listener}. */
    public static Set<String> tags(SvgProfile profile) {
        return Collections.unmodifiableSet((profile == SvgProfile.TINY ? ATTRIBUTES : EXTENDED_ATTRIBUTES).keySet());
    }

    /** The attributes an element may have, properties included, or null if the profile has no such element. */
    public static Set<String> attributes(SvgProfile profile, String tag) {
        return (profile == SvgProfile.TINY ? ATTRIBUTES : EXTENDED_ATTRIBUTES).get(tag);
    }

    /** The children an element may have, or null if it {@link #isTransparent} or the profile has no such element. */
    public static Set<String> children(SvgProfile profile, String tag) {
        return (profile == SvgProfile.TINY ? CHILDREN : EXTENDED_CHILDREN).get(tag);
    }

    /** Whether the element may contain what its parent may contain: {@code a}, {@code switch} and {@code tspan}. */
    public static boolean isTransparent(String tag) {
        return ATTRIBUTES.containsKey(tag) && !CHILDREN.containsKey(tag);
    }
}
