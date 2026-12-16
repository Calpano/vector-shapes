package com.calpano.vectorshapes.value;

/** The keywords of SVG, one enum per attribute or group of attributes. {@code inherit} is not among them, see {@code IElement.inherit}. */
public final class Keywords {

    private Keywords() {
    }

    /** How the inside of an outline that crosses itself is found. */
    public enum FillRule implements IKeyword {
        NONZERO("nonzero"),
        EVENODD("evenodd");

        private final String keyword;

        FillRule(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The ends of open strokes. */
    public enum LineCap implements IKeyword {
        BUTT("butt"),
        ROUND("round"),
        SQUARE("square");

        private final String keyword;

        LineCap(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The corners of strokes. */
    public enum LineJoin implements IKeyword {
        MITER("miter"),
        ROUND("round"),
        BEVEL("bevel");

        private final String keyword;

        LineJoin(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether a stroke keeps its width under transformation. */
    public enum VectorEffect implements IKeyword {
        NONE("none"),
        NON_SCALING_STROKE("non-scaling-stroke");

        private final String keyword;

        VectorEffect(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What color interpolation favors. */
    public enum ColorRendering implements IKeyword {
        AUTO("auto"),
        OPTIMIZE_SPEED("optimizeSpeed"),
        OPTIMIZE_QUALITY("optimizeQuality");

        private final String keyword;

        ColorRendering(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What image scaling favors. */
    public enum ImageRendering implements IKeyword {
        AUTO("auto"),
        OPTIMIZE_SPEED("optimizeSpeed"),
        OPTIMIZE_QUALITY("optimizeQuality");

        private final String keyword;

        ImageRendering(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What drawing shapes favors. */
    public enum ShapeRendering implements IKeyword {
        AUTO("auto"),
        OPTIMIZE_SPEED("optimizeSpeed"),
        CRISP_EDGES("crispEdges"),
        GEOMETRIC_PRECISION("geometricPrecision");

        private final String keyword;

        ShapeRendering(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What drawing text favors. */
    public enum TextRendering implements IKeyword {
        AUTO("auto"),
        OPTIMIZE_SPEED("optimizeSpeed"),
        OPTIMIZE_LEGIBILITY("optimizeLegibility"),
        GEOMETRIC_PRECISION("geometricPrecision");

        private final String keyword;

        TextRendering(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** A hint whether caching the rendered element pays. */
    public enum BufferedRendering implements IKeyword {
        AUTO("auto"),
        DYNAMIC("dynamic"),
        STATIC("static");

        private final String keyword;

        BufferedRendering(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether an element is painted; hidden ones still take up space. */
    public enum Visibility implements IKeyword {
        VISIBLE("visible"),
        HIDDEN("hidden");

        private final String keyword;

        Visibility(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether an element is rendered. SVG only distinguishes {@code none} from all the others. */
    public enum Display implements IKeyword {
        INLINE("inline"),
        BLOCK("block"),
        LIST_ITEM("list-item"),
        RUN_IN("run-in"),
        COMPACT("compact"),
        MARKER("marker"),
        TABLE("table"),
        INLINE_TABLE("inline-table"),
        TABLE_ROW_GROUP("table-row-group"),
        TABLE_HEADER_GROUP("table-header-group"),
        TABLE_FOOTER_GROUP("table-footer-group"),
        TABLE_ROW("table-row"),
        TABLE_COLUMN_GROUP("table-column-group"),
        TABLE_COLUMN("table-column"),
        TABLE_CELL("table-cell"),
        TABLE_CAPTION("table-caption"),
        NONE("none");

        private final String keyword;

        Display(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Which parts of an element the pointer can hit. */
    public enum PointerEvents implements IKeyword {
        VISIBLE_PAINTED("visiblePainted"),
        VISIBLE_FILL("visibleFill"),
        VISIBLE_STROKE("visibleStroke"),
        VISIBLE("visible"),
        PAINTED("painted"),
        FILL("fill"),
        STROKE("stroke"),
        ALL("all"),
        NONE("none");

        private final String keyword;

        PointerEvents(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The base writing direction. */
    public enum Direction implements IKeyword {
        LTR("ltr"),
        RTL("rtl");

        private final String keyword;

        Direction(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How {@code direction} applies to nested text. */
    public enum UnicodeBidi implements IKeyword {
        NORMAL("normal"),
        EMBED("embed"),
        BIDI_OVERRIDE("bidi-override");

        private final String keyword;

        UnicodeBidi(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Upright or slanted. */
    public enum FontStyle implements IKeyword {
        NORMAL("normal"),
        ITALIC("italic"),
        OBLIQUE("oblique");

        private final String keyword;

        FontStyle(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Small capitals or not. */
    public enum FontVariant implements IKeyword {
        NORMAL("normal"),
        SMALL_CAPS("small-caps");

        private final String keyword;

        FontVariant(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How bold text is. */
    public enum FontWeight implements IKeyword {
        NORMAL("normal"),
        BOLD("bold"),
        BOLDER("bolder"),
        LIGHTER("lighter"),
        W100("100"),
        W200("200"),
        W300("300"),
        W400("400"),
        W500("500"),
        W600("600"),
        W700("700"),
        W800("800"),
        W900("900");

        private final String keyword;

        FontWeight(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Which point of a line of text is at its position. */
    public enum TextAnchor implements IKeyword {
        START("start"),
        MIDDLE("middle"),
        END("end");

        private final String keyword;

        TextAnchor(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Lines along text. */
    public enum TextDecoration implements IKeyword {
        NONE("none"),
        UNDERLINE("underline"),
        OVERLINE("overline"),
        LINE_THROUGH("line-through");

        private final String keyword;

        TextDecoration(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What changes when text is fitted to a {@code textLength}. */
    public enum LengthAdjust implements IKeyword {
        SPACING("spacing"),
        SPACING_AND_GLYPHS("spacingAndGlyphs");

        private final String keyword;

        LengthAdjust(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The alignment of lines in a {@code textArea}. */
    public enum TextAlign implements IKeyword {
        START("start"),
        CENTER("center"),
        END("end");

        private final String keyword;

        TextAlign(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The vertical alignment in a {@code textArea}. */
    public enum DisplayAlign implements IKeyword {
        AUTO("auto"),
        BEFORE("before"),
        CENTER("center"),
        AFTER("after");

        private final String keyword;

        DisplayAlign(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How a gradient goes on beyond its ends: with the last color, mirrored, or from the start again. */
    public enum SpreadMethod implements IKeyword {
        PAD("pad"),
        REFLECT("reflect"),
        REPEAT("repeat");

        private final String keyword;

        SpreadMethod(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What a gradient's coordinates refer to. */
    public enum GradientUnits implements IKeyword {
        USER_SPACE_ON_USE("userSpaceOnUse"),
        OBJECT_BOUNDING_BOX("objectBoundingBox");

        private final String keyword;

        GradientUnits(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How the view box is placed in the viewport if their proportions differ; {@code none} distorts. */
    public enum Align implements IKeyword {
        NONE("none"),
        X_MIN_Y_MIN("xMinYMin"),
        X_MID_Y_MIN("xMidYMin"),
        X_MAX_Y_MIN("xMaxYMin"),
        X_MIN_Y_MID("xMinYMid"),
        X_MID_Y_MID("xMidYMid"),
        X_MAX_Y_MID("xMaxYMid"),
        X_MIN_Y_MAX("xMinYMax"),
        X_MID_Y_MAX("xMidYMax"),
        X_MAX_Y_MAX("xMaxYMax");

        private final String keyword;

        Align(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether an element can get the focus. */
    public enum Focusable implements IKeyword {
        AUTO("auto"),
        TRUE("true"),
        FALSE("false");

        private final String keyword;

        Focusable(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether the focus is shown. */
    public enum FocusHighlight implements IKeyword {
        AUTO("auto"),
        NONE("none");

        private final String keyword;

        FocusHighlight(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether the user can edit the text. */
    public enum Editable implements IKeyword {
        NONE("none"),
        SIMPLE("simple");

        private final String keyword;

        Editable(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How white space in text is treated. */
    public enum XmlSpace implements IKeyword {
        DEFAULT("default"),
        PRESERVE("preserve");

        private final String keyword;

        XmlSpace(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What following a link does. The specification fixes the value for all elements but {@code a}. */
    public enum XLinkShow implements IKeyword {
        NEW("new"),
        REPLACE("replace"),
        EMBED("embed"),
        OTHER("other");

        private final String keyword;

        XLinkShow(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** When a link is followed. The specification fixes the value for each element. */
    public enum XLinkActuate implements IKeyword {
        ON_LOAD("onLoad"),
        ON_REQUEST("onRequest");

        private final String keyword;

        XLinkActuate(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The version of SVG. */
    public enum Version implements IKeyword {
        V1_0("1.0"),
        V1_1("1.1"),
        V1_2("1.2");

        private final String keyword;

        Version(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The profile of SVG. */
    public enum BaseProfile implements IKeyword {
        NONE("none"),
        TINY("tiny"),
        BASIC("basic"),
        FULL("full");

        private final String keyword;

        BaseProfile(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether the user may zoom and pan. */
    public enum ZoomAndPan implements IKeyword {
        DISABLE("disable"),
        MAGNIFY("magnify");

        private final String keyword;

        ZoomAndPan(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** When time starts running. */
    public enum TimelineBegin implements IKeyword {
        ON_LOAD("onLoad"),
        ON_START("onStart");

        private final String keyword;

        TimelineBegin(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether the user may seek backwards. */
    public enum PlaybackOrder implements IKeyword {
        ALL("all"),
        FORWARD_ONLY("forwardOnly");

        private final String keyword;

        PlaybackOrder(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How a medium keeps to the document's time. */
    public enum SyncBehavior implements IKeyword {
        CAN_SLIP("canSlip"),
        LOCKED("locked"),
        INDEPENDENT("independent"),
        DEFAULT("default");

        private final String keyword;

        SyncBehavior(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The {@code syncBehavior} of descendants that do not set one. */
    public enum SyncBehaviorDefault implements IKeyword {
        CAN_SLIP("canSlip"),
        LOCKED("locked"),
        INDEPENDENT("independent"),
        INHERIT("inherit");

        private final String keyword;

        SyncBehaviorDefault(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether a medium is shown before it starts. */
    public enum InitialVisibility implements IKeyword {
        WHEN_STARTED("whenStarted"),
        ALWAYS("always");

        private final String keyword;

        InitialVisibility(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether a video is drawn on top of everything. */
    public enum Overlay implements IKeyword {
        NONE("none"),
        TOP("top");

        private final String keyword;

        Overlay(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether a video is transformed, or pinned to a pixel position. */
    public enum TransformBehavior implements IKeyword {
        GEOMETRIC("geometric"),
        PINNED("pinned"),
        PINNED90("pinned90"),
        PINNED180("pinned180"),
        PINNED270("pinned270");

        private final String keyword;

        TransformBehavior(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** When an animation may start again. */
    public enum Restart implements IKeyword {
        ALWAYS("always"),
        NEVER("never"),
        WHEN_NOT_ACTIVE("whenNotActive");

        private final String keyword;

        Restart(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What remains after the end: nothing, or the last state. */
    public enum TimingFill implements IKeyword {
        REMOVE("remove"),
        FREEZE("freeze");

        private final String keyword;

        TimingFill(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether each repetition builds on the one before. */
    public enum Accumulate implements IKeyword {
        NONE("none"),
        SUM("sum");

        private final String keyword;

        Accumulate(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether an animation replaces the underlying value or adds to it. */
    public enum Additive implements IKeyword {
        REPLACE("replace"),
        SUM("sum");

        private final String keyword;

        Additive(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Where to look for the animated attribute. */
    public enum AttributeType implements IKeyword {
        XML("XML"),
        CSS("CSS"),
        AUTO("auto");

        private final String keyword;

        AttributeType(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How values are interpolated. */
    public enum CalcMode implements IKeyword {
        DISCRETE("discrete"),
        LINEAR("linear"),
        PACED("paced"),
        SPLINE("spline");

        private final String keyword;

        CalcMode(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The transformation that {@code animateTransform} changes. */
    public enum AnimatedTransform implements IKeyword {
        TRANSLATE("translate"),
        SCALE("scale"),
        ROTATE("rotate"),
        SKEW_X("skewX"),
        SKEW_Y("skewY");

        private final String keyword;

        AnimatedTransform(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** When a listener is called. */
    public enum Phase implements IKeyword {
        DEFAULT("default"),
        CAPTURE("capture");

        private final String keyword;

        Phase(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether an event travels on. */
    public enum Propagate implements IKeyword {
        CONTINUE("continue"),
        STOP("stop");

        private final String keyword;

        Propagate(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether the default action happens. */
    public enum DefaultAction implements IKeyword {
        PERFORM("perform"),
        CANCEL("cancel");

        private final String keyword;

        DefaultAction(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How a filter mixes two images. SVG 1.1 has the first five, CSS the others. */
    public enum BlendMode implements IKeyword {
        NORMAL("normal"),
        MULTIPLY("multiply"),
        SCREEN("screen"),
        DARKEN("darken"),
        LIGHTEN("lighten"),
        OVERLAY("overlay"),
        COLOR_DODGE("color-dodge"),
        COLOR_BURN("color-burn"),
        HARD_LIGHT("hard-light"),
        SOFT_LIGHT("soft-light"),
        DIFFERENCE("difference"),
        EXCLUSION("exclusion"),
        HUE("hue"),
        SATURATION("saturation"),
        COLOR("color"),
        LUMINOSITY("luminosity");

        private final String keyword;

        BlendMode(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** One of the channels of an image. */
    public enum ChannelSelector implements IKeyword {
        R("R"),
        G("G"),
        B("B"),
        A("A");

        private final String keyword;

        ChannelSelector(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The color space that filters calculate in. */
    public enum ColorInterpolation implements IKeyword {
        AUTO("auto"),
        SRGB("sRGB"),
        LINEAR_RGB("linearRGB");

        private final String keyword;

        ColorInterpolation(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What the values of a color matrix mean. */
    public enum ColorMatrixType implements IKeyword {
        MATRIX("matrix"),
        SATURATE("saturate"),
        HUE_ROTATE("hueRotate"),
        LUMINANCE_TO_ALPHA("luminanceToAlpha");

        private final String keyword;

        ColorMatrixType(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** How a filter puts one image onto another. */
    public enum CompositeOperator implements IKeyword {
        OVER("over"),
        IN("in"),
        OUT("out"),
        ATOP("atop"),
        XOR("xor"),
        ARITHMETIC("arithmetic");

        private final String keyword;

        CompositeOperator(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What a convolution sees beyond the edges of the image. */
    public enum EdgeMode implements IKeyword {
        DUPLICATE("duplicate"),
        WRAP("wrap"),
        NONE("none");

        private final String keyword;

        EdgeMode(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The images that a filter starts with: the element itself, or just its shape in black. */
    public enum FilterInput implements IKeyword {
        SOURCE_GRAPHIC("SourceGraphic"),
        SOURCE_ALPHA("SourceAlpha");

        private final String keyword;

        FilterInput(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What the size of a marker refers to. */
    public enum MarkerUnits implements IKeyword {
        STROKE_WIDTH("strokeWidth"),
        USER_SPACE_ON_USE("userSpaceOnUse");

        private final String keyword;

        MarkerUnits(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether a filter makes shapes thinner or fatter. */
    public enum MorphologyOperator implements IKeyword {
        ERODE("erode"),
        DILATE("dilate");

        private final String keyword;

        MorphologyOperator(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether content is shown beyond the edges. */
    public enum Overflow implements IKeyword {
        VISIBLE("visible"),
        HIDDEN("hidden"),
        SCROLL("scroll"),
        AUTO("auto");

        private final String keyword;

        Overflow(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** Whether noise fits together at the edges. */
    public enum StitchTiles implements IKeyword {
        STITCH("stitch"),
        NO_STITCH("noStitch");

        private final String keyword;

        StitchTiles(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The kind of function that changes a channel. */
    public enum TransferType implements IKeyword {
        IDENTITY("identity"),
        TABLE("table"),
        DISCRETE("discrete"),
        LINEAR("linear"),
        GAMMA("gamma");

        private final String keyword;

        TransferType(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** The kind of noise. */
    public enum TurbulenceType implements IKeyword {
        FRACTAL_NOISE("fractalNoise"),
        TURBULENCE("turbulence");

        private final String keyword;

        TurbulenceType(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /** What the coordinates of a clip path, mask, pattern or filter refer to: user space, or fractions of the box of the element that uses it. */
    public enum Units implements IKeyword {
        USER_SPACE_ON_USE("userSpaceOnUse"),
        OBJECT_BOUNDING_BOX("objectBoundingBox");

        private final String keyword;

        Units(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }
}
