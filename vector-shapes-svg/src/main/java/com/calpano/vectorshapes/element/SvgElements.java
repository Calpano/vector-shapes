package com.calpano.vectorshapes.element;

/** Makes elements by their tag, without reflection, which J2CL lacks. */
public final class SvgElements {

    private SvgElements() {
    }

    /** A new element for a tag of SVG, such as {@code rect}, or {@code ev:listener}; null for a tag the model does not know. */
    public static SvgElement<?> create(String tag) {
        switch (tag) {
            case "a":
                return new SvgA();
            case "animate":
                return new SvgAnimate();
            case "animateColor":
                return new SvgAnimateColor();
            case "animateMotion":
                return new SvgAnimateMotion();
            case "animateTransform":
                return new SvgAnimateTransform();
            case "animation":
                return new SvgAnimation();
            case "audio":
                return new SvgAudio();
            case "circle":
                return new SvgCircle();
            case "clipPath":
                return new SvgClipPath();
            case "defs":
                return new SvgDefs();
            case "desc":
                return new SvgDesc();
            case "discard":
                return new SvgDiscard();
            case "ellipse":
                return new SvgEllipse();
            case "ev:listener":
                return new SvgListener();
            case "feBlend":
                return new SvgFeBlend();
            case "feColorMatrix":
                return new SvgFeColorMatrix();
            case "feComponentTransfer":
                return new SvgFeComponentTransfer();
            case "feComposite":
                return new SvgFeComposite();
            case "feConvolveMatrix":
                return new SvgFeConvolveMatrix();
            case "feDiffuseLighting":
                return new SvgFeDiffuseLighting();
            case "feDisplacementMap":
                return new SvgFeDisplacementMap();
            case "feDistantLight":
                return new SvgFeDistantLight();
            case "feDropShadow":
                return new SvgFeDropShadow();
            case "feFlood":
                return new SvgFeFlood();
            case "feFuncA":
                return new SvgFeFuncA();
            case "feFuncB":
                return new SvgFeFuncB();
            case "feFuncG":
                return new SvgFeFuncG();
            case "feFuncR":
                return new SvgFeFuncR();
            case "feGaussianBlur":
                return new SvgFeGaussianBlur();
            case "feImage":
                return new SvgFeImage();
            case "feMerge":
                return new SvgFeMerge();
            case "feMergeNode":
                return new SvgFeMergeNode();
            case "feMorphology":
                return new SvgFeMorphology();
            case "feOffset":
                return new SvgFeOffset();
            case "fePointLight":
                return new SvgFePointLight();
            case "feSpecularLighting":
                return new SvgFeSpecularLighting();
            case "feSpotLight":
                return new SvgFeSpotLight();
            case "feTile":
                return new SvgFeTile();
            case "feTurbulence":
                return new SvgFeTurbulence();
            case "filter":
                return new SvgFilter();
            case "font":
                return new SvgFont();
            case "font-face":
                return new SvgFontFace();
            case "font-face-src":
                return new SvgFontFaceSrc();
            case "font-face-uri":
                return new SvgFontFaceUri();
            case "foreignObject":
                return new SvgForeignObject();
            case "g":
                return new SvgG();
            case "glyph":
                return new SvgGlyph();
            case "handler":
                return new SvgHandler();
            case "hkern":
                return new SvgHkern();
            case "image":
                return new SvgImage();
            case "line":
                return new SvgLine();
            case "linearGradient":
                return new SvgLinearGradient();
            case "marker":
                return new SvgMarker();
            case "mask":
                return new SvgMask();
            case "metadata":
                return new SvgMetadata();
            case "missing-glyph":
                return new SvgMissingGlyph();
            case "mpath":
                return new SvgMpath();
            case "path":
                return new SvgPath();
            case "pattern":
                return new SvgPattern();
            case "polygon":
                return new SvgPolygon();
            case "polyline":
                return new SvgPolyline();
            case "prefetch":
                return new SvgPrefetch();
            case "radialGradient":
                return new SvgRadialGradient();
            case "rect":
                return new SvgRect();
            case "script":
                return new SvgScript();
            case "set":
                return new SvgSet();
            case "solidColor":
                return new SvgSolidColor();
            case "stop":
                return new SvgStop();
            case "svg":
                return new SvgRoot();
            case "switch":
                return new SvgSwitch();
            case "tbreak":
                return new SvgTbreak();
            case "text":
                return new SvgText();
            case "textArea":
                return new SvgTextArea();
            case "textPath":
                return new SvgTextPath();
            case "title":
                return new SvgTitle();
            case "tspan":
                return new SvgTspan();
            case "use":
                return new SvgUse();
            case "video":
                return new SvgVideo();
            default:
                return null;
        }
    }
}
