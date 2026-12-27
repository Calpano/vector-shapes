package com.calpano.vectorshapes.attribute;

import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgSpec;
import com.calpano.vectorshapes.value.IColor;
import com.calpano.vectorshapes.value.IPaint;
import com.calpano.vectorshapes.value.Keywords.Accumulate;
import com.calpano.vectorshapes.value.Keywords.Additive;
import com.calpano.vectorshapes.value.Keywords.AnimatedTransform;
import com.calpano.vectorshapes.value.Keywords.AttributeType;
import com.calpano.vectorshapes.value.Keywords.BaseProfile;
import com.calpano.vectorshapes.value.Keywords.BlendMode;
import com.calpano.vectorshapes.value.Keywords.BufferedRendering;
import com.calpano.vectorshapes.value.Keywords.CalcMode;
import com.calpano.vectorshapes.value.Keywords.ChannelSelector;
import com.calpano.vectorshapes.value.Keywords.ColorInterpolation;
import com.calpano.vectorshapes.value.Keywords.ColorMatrixType;
import com.calpano.vectorshapes.value.Keywords.ColorRendering;
import com.calpano.vectorshapes.value.Keywords.CompositeOperator;
import com.calpano.vectorshapes.value.Keywords.DefaultAction;
import com.calpano.vectorshapes.value.Keywords.Direction;
import com.calpano.vectorshapes.value.Keywords.Display;
import com.calpano.vectorshapes.value.Keywords.DisplayAlign;
import com.calpano.vectorshapes.value.Keywords.EdgeMode;
import com.calpano.vectorshapes.value.Keywords.Editable;
import com.calpano.vectorshapes.value.Keywords.FillRule;
import com.calpano.vectorshapes.value.Keywords.FocusHighlight;
import com.calpano.vectorshapes.value.Keywords.Focusable;
import com.calpano.vectorshapes.value.Keywords.FontStyle;
import com.calpano.vectorshapes.value.Keywords.FontVariant;
import com.calpano.vectorshapes.value.Keywords.FontWeight;
import com.calpano.vectorshapes.value.Keywords.GradientUnits;
import com.calpano.vectorshapes.value.Keywords.ImageRendering;
import com.calpano.vectorshapes.value.Keywords.InitialVisibility;
import com.calpano.vectorshapes.value.Keywords.LengthAdjust;
import com.calpano.vectorshapes.value.Keywords.LineCap;
import com.calpano.vectorshapes.value.Keywords.LineJoin;
import com.calpano.vectorshapes.value.Keywords.MarkerUnits;
import com.calpano.vectorshapes.value.Keywords.MorphologyOperator;
import com.calpano.vectorshapes.value.Keywords.Overflow;
import com.calpano.vectorshapes.value.Keywords.Overlay;
import com.calpano.vectorshapes.value.Keywords.Phase;
import com.calpano.vectorshapes.value.Keywords.PlaybackOrder;
import com.calpano.vectorshapes.value.Keywords.PointerEvents;
import com.calpano.vectorshapes.value.Keywords.Propagate;
import com.calpano.vectorshapes.value.Keywords.Restart;
import com.calpano.vectorshapes.value.Keywords.ShapeRendering;
import com.calpano.vectorshapes.value.Keywords.SpreadMethod;
import com.calpano.vectorshapes.value.Keywords.StitchTiles;
import com.calpano.vectorshapes.value.Keywords.SyncBehavior;
import com.calpano.vectorshapes.value.Keywords.SyncBehaviorDefault;
import com.calpano.vectorshapes.value.Keywords.TextAlign;
import com.calpano.vectorshapes.value.Keywords.TextAnchor;
import com.calpano.vectorshapes.value.Keywords.TextDecoration;
import com.calpano.vectorshapes.value.Keywords.TextRendering;
import com.calpano.vectorshapes.value.Keywords.TimelineBegin;
import com.calpano.vectorshapes.value.Keywords.TimingFill;
import com.calpano.vectorshapes.value.Keywords.TransferType;
import com.calpano.vectorshapes.value.Keywords.TransformBehavior;
import com.calpano.vectorshapes.value.Keywords.TurbulenceType;
import com.calpano.vectorshapes.value.Keywords.UnicodeBidi;
import com.calpano.vectorshapes.value.Keywords.Units;
import com.calpano.vectorshapes.value.Keywords.VectorEffect;
import com.calpano.vectorshapes.value.Keywords.Version;
import com.calpano.vectorshapes.value.Keywords.Visibility;
import com.calpano.vectorshapes.value.Keywords.XLinkActuate;
import com.calpano.vectorshapes.value.Keywords.XLinkShow;
import com.calpano.vectorshapes.value.Keywords.XmlSpace;
import com.calpano.vectorshapes.value.Keywords.ZoomAndPan;
import com.calpano.vectorshapes.value.SvgAspectRatio;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgOrient;
import com.calpano.vectorshapes.value.SvgPoints;
import com.calpano.vectorshapes.value.SvgTransform;
import com.calpano.vectorshapes.value.SvgViewBox;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The attributes and properties of SVG Tiny 1.2, and those added by {@code SvgProfile.EXTENDED}. Those that take
 * other values on some elements are here once for each kind of value, like {@link #FILL} and {@link #TIMING_FILL}.
 */
public final class SvgAttributes {

    private SvgAttributes() {
    }

    public static final SvgAttribute<String> ABOUT = SvgAttribute.text("about");
    public static final SvgAttribute<Double> ACCENT_HEIGHT = SvgAttribute.number("accent-height");
    public static final SvgAttribute<Accumulate> ACCUMULATE = SvgAttribute.keyword("accumulate", Accumulate.values());
    public static final SvgAttribute<Additive> ADDITIVE = SvgAttribute.keyword("additive", Additive.values());
    public static final SvgAttribute<Double> ALPHABETIC = SvgAttribute.number("alphabetic");
    public static final SvgAttribute<Double> AMPLITUDE = SvgAttribute.number("amplitude");
    public static final SvgAttribute<String> ARABIC_FORM = SvgAttribute.text("arabic-form");
    public static final SvgAttribute<Double> ASCENT = SvgAttribute.number("ascent");
    public static final SvgAttribute<String> ATTRIBUTE_NAME = SvgAttribute.text("attributeName");
    public static final SvgAttribute<AttributeType> ATTRIBUTE_TYPE = SvgAttribute.keyword("attributeType", AttributeType.values());
    public static final SvgAttribute<Double> AUDIO_LEVEL = SvgAttribute.number("audio-level");
    public static final SvgAttribute<Double> AZIMUTH = SvgAttribute.number("azimuth");
    public static final SvgAttribute<Double> BANDWIDTH = SvgAttribute.number("bandwidth");
    public static final SvgAttribute<List<Double>> BASE_FREQUENCY = SvgAttribute.numbers("baseFrequency", " ");
    public static final SvgAttribute<BaseProfile> BASE_PROFILE = SvgAttribute.keyword("baseProfile", BaseProfile.values());
    public static final SvgAttribute<String> BBOX = SvgAttribute.text("bbox");
    public static final SvgAttribute<String> BEGIN = SvgAttribute.text("begin");
    public static final SvgAttribute<Double> BIAS = SvgAttribute.number("bias");
    public static final SvgAttribute<BufferedRendering> BUFFERED_RENDERING = SvgAttribute.keyword("buffered-rendering", BufferedRendering.values());
    public static final SvgAttribute<String> BY = SvgAttribute.text("by");
    public static final SvgAttribute<CalcMode> CALC_MODE = SvgAttribute.keyword("calcMode", CalcMode.values());
    public static final SvgAttribute<Double> CAP_HEIGHT = SvgAttribute.number("cap-height");
    public static final SvgAttribute<List<String>> CLASS = SvgAttribute.texts("class", " ");
    public static final SvgAttribute<String> CLIP_PATH = SvgAttribute.text("clip-path");
    public static final SvgAttribute<Units> CLIP_PATH_UNITS = SvgAttribute.keyword("clipPathUnits", Units.values());
    public static final SvgAttribute<FillRule> CLIP_RULE = SvgAttribute.keyword("clip-rule", FillRule.values());
    public static final SvgAttribute<IColor> COLOR = SvgAttribute.value("color", IColor::of);
    public static final SvgAttribute<ColorInterpolation> COLOR_INTERPOLATION_FILTERS = SvgAttribute.keyword("color-interpolation-filters", ColorInterpolation.values());
    public static final SvgAttribute<ColorMatrixType> COLOR_MATRIX_TYPE = SvgAttribute.keyword("type", ColorMatrixType.values());
    public static final SvgAttribute<List<Double>> COLOR_MATRIX_VALUES = SvgAttribute.numbers("values", " ");
    public static final SvgAttribute<ColorRendering> COLOR_RENDERING = SvgAttribute.keyword("color-rendering", ColorRendering.values());
    public static final SvgAttribute<CompositeOperator> COMPOSITE_OPERATOR = SvgAttribute.keyword("operator", CompositeOperator.values());
    public static final SvgAttribute<String> CONTENT = SvgAttribute.text("content");
    public static final SvgAttribute<String> CONTENT_SCRIPT_TYPE = SvgAttribute.text("contentScriptType");
    public static final SvgAttribute<Double> CX = SvgAttribute.length("cx");
    public static final SvgAttribute<Double> CY = SvgAttribute.length("cy");
    public static final SvgAttribute<Path> D = SvgAttribute.path("d");
    public static final SvgAttribute<String> DATATYPE = SvgAttribute.text("datatype");
    public static final SvgAttribute<DefaultAction> DEFAULT_ACTION = SvgAttribute.keyword("defaultAction", DefaultAction.values());
    public static final SvgAttribute<Double> DESCENT = SvgAttribute.number("descent");
    public static final SvgAttribute<Double> DIFFUSE_CONSTANT = SvgAttribute.number("diffuseConstant");
    public static final SvgAttribute<Direction> DIRECTION = SvgAttribute.keyword("direction", Direction.values());
    public static final SvgAttribute<Display> DISPLAY = SvgAttribute.keyword("display", Display.values());
    public static final SvgAttribute<DisplayAlign> DISPLAY_ALIGN = SvgAttribute.keyword("display-align", DisplayAlign.values());
    public static final SvgAttribute<Double> DIVISOR = SvgAttribute.number("divisor");
    public static final SvgAttribute<String> DUR = SvgAttribute.text("dur");
    public static final SvgAttribute<Double> DX = SvgAttribute.number("dx");
    public static final SvgAttribute<List<Double>> DX_LIST = SvgAttribute.numbers("dx", ",");
    public static final SvgAttribute<Double> DY = SvgAttribute.number("dy");
    public static final SvgAttribute<List<Double>> DY_LIST = SvgAttribute.numbers("dy", ",");
    public static final SvgAttribute<EdgeMode> EDGE_MODE = SvgAttribute.keyword("edgeMode", EdgeMode.values());
    public static final SvgAttribute<Editable> EDITABLE = SvgAttribute.keyword("editable", Editable.values());
    public static final SvgAttribute<Double> ELEVATION = SvgAttribute.number("elevation");
    public static final SvgAttribute<String> END = SvgAttribute.text("end");
    public static final SvgAttribute<String> EVENT = SvgAttribute.text("event");
    public static final SvgAttribute<String> EV_EVENT = SvgAttribute.text("ev:event");
    public static final SvgAttribute<Double> EXPONENT = SvgAttribute.number("exponent");
    public static final SvgAttribute<Boolean> EXTERNAL_RESOURCES_REQUIRED = SvgAttribute.flag("externalResourcesRequired");
    public static final SvgAttribute<String> FACE_FONT_STYLE = SvgAttribute.text("font-style");
    public static final SvgAttribute<String> FACE_FONT_VARIANT = SvgAttribute.text("font-variant");
    public static final SvgAttribute<String> FACE_FONT_WEIGHT = SvgAttribute.text("font-weight");
    public static final SvgAttribute<IPaint> FILL = SvgAttribute.value("fill", IPaint::of);
    public static final SvgAttribute<Double> FILL_OPACITY = SvgAttribute.number("fill-opacity");
    public static final SvgAttribute<FillRule> FILL_RULE = SvgAttribute.keyword("fill-rule", FillRule.values());
    public static final SvgAttribute<String> FILTER = SvgAttribute.text("filter");
    public static final SvgAttribute<Units> FILTER_UNITS = SvgAttribute.keyword("filterUnits", Units.values());
    public static final SvgAttribute<IColor> FLOOD_COLOR = SvgAttribute.value("flood-color", IColor::of);
    public static final SvgAttribute<Double> FLOOD_OPACITY = SvgAttribute.number("flood-opacity");
    public static final SvgAttribute<Focusable> FOCUSABLE = SvgAttribute.keyword("focusable", Focusable.values());
    public static final SvgAttribute<FocusHighlight> FOCUS_HIGHLIGHT = SvgAttribute.keyword("focusHighlight", FocusHighlight.values());
    public static final SvgAttribute<String> FONT_FAMILY = SvgAttribute.text("font-family");
    public static final SvgAttribute<Double> FONT_SIZE = SvgAttribute.length("font-size");
    public static final SvgAttribute<String> FONT_STRETCH = SvgAttribute.text("font-stretch");
    public static final SvgAttribute<FontStyle> FONT_STYLE = SvgAttribute.keyword("font-style", FontStyle.values());
    public static final SvgAttribute<FontVariant> FONT_VARIANT = SvgAttribute.keyword("font-variant", FontVariant.values());
    public static final SvgAttribute<FontWeight> FONT_WEIGHT = SvgAttribute.keyword("font-weight", FontWeight.values());
    public static final SvgAttribute<Double> FR = SvgAttribute.length("fr");
    public static final SvgAttribute<String> FROM = SvgAttribute.text("from");
    public static final SvgAttribute<Double> FX = SvgAttribute.length("fx");
    public static final SvgAttribute<Double> FY = SvgAttribute.length("fy");
    public static final SvgAttribute<String> G1 = SvgAttribute.text("g1");
    public static final SvgAttribute<String> G2 = SvgAttribute.text("g2");
    public static final SvgAttribute<String> GLYPH_NAME = SvgAttribute.text("glyph-name");
    public static final SvgAttribute<SvgTransform> GRADIENT_TRANSFORM = SvgAttribute.value("gradientTransform", SvgTransform::parse);
    public static final SvgAttribute<GradientUnits> GRADIENT_UNITS = SvgAttribute.keyword("gradientUnits", GradientUnits.values());
    public static final SvgAttribute<String> HANDLER = SvgAttribute.text("handler");
    public static final SvgAttribute<Double> HANGING = SvgAttribute.number("hanging");
    public static final SvgAttribute<Double> HEIGHT = SvgAttribute.length("height");
    public static final SvgAttribute<Double> HORIZ_ADV_X = SvgAttribute.number("horiz-adv-x");
    public static final SvgAttribute<Double> HORIZ_ORIGIN_X = SvgAttribute.number("horiz-origin-x");
    public static final SvgAttribute<String> ID = SvgAttribute.text("id");
    public static final SvgAttribute<Double> IDEOGRAPHIC = SvgAttribute.number("ideographic");
    public static final SvgAttribute<ImageRendering> IMAGE_RENDERING = SvgAttribute.keyword("image-rendering", ImageRendering.values());
    public static final SvgAttribute<String> IN = SvgAttribute.text("in");
    public static final SvgAttribute<String> IN2 = SvgAttribute.text("in2");
    public static final SvgAttribute<InitialVisibility> INITIAL_VISIBILITY = SvgAttribute.keyword("initialVisibility", InitialVisibility.values());
    public static final SvgAttribute<Double> INTERCEPT = SvgAttribute.number("intercept");
    public static final SvgAttribute<Double> K = SvgAttribute.number("k");
    public static final SvgAttribute<Double> K1 = SvgAttribute.number("k1");
    public static final SvgAttribute<Double> K2 = SvgAttribute.number("k2");
    public static final SvgAttribute<Double> K3 = SvgAttribute.number("k3");
    public static final SvgAttribute<Double> K4 = SvgAttribute.number("k4");
    public static final SvgAttribute<List<Double>> KERNEL_MATRIX = SvgAttribute.numbers("kernelMatrix", " ");
    public static final SvgAttribute<List<Double>> KERNEL_UNIT_LENGTH = SvgAttribute.numbers("kernelUnitLength", " ");
    public static final SvgAttribute<List<Double>> KEY_POINTS = SvgAttribute.numbers("keyPoints", ";");
    public static final SvgAttribute<String> KEY_SPLINES = SvgAttribute.text("keySplines");
    public static final SvgAttribute<List<Double>> KEY_TIMES = SvgAttribute.numbers("keyTimes", ";");
    public static final SvgAttribute<List<String>> LANG = SvgAttribute.texts("lang", ",");
    public static final SvgAttribute<LengthAdjust> LENGTH_ADJUST = SvgAttribute.keyword("lengthAdjust", LengthAdjust.values());
    public static final SvgAttribute<IColor> LIGHTING_COLOR = SvgAttribute.value("lighting-color", IColor::of);
    public static final SvgAttribute<Double> LIMITING_CONE_ANGLE = SvgAttribute.number("limitingConeAngle");
    public static final SvgAttribute<Double> LINE_INCREMENT = SvgAttribute.number("line-increment");
    public static final SvgAttribute<String> MARKER_END = SvgAttribute.text("marker-end");
    public static final SvgAttribute<Double> MARKER_HEIGHT = SvgAttribute.length("markerHeight");
    public static final SvgAttribute<String> MARKER_MID = SvgAttribute.text("marker-mid");
    public static final SvgAttribute<String> MARKER_START = SvgAttribute.text("marker-start");
    public static final SvgAttribute<MarkerUnits> MARKER_UNITS = SvgAttribute.keyword("markerUnits", MarkerUnits.values());
    public static final SvgAttribute<Double> MARKER_WIDTH = SvgAttribute.length("markerWidth");
    public static final SvgAttribute<String> MASK = SvgAttribute.text("mask");
    public static final SvgAttribute<Units> MASK_CONTENT_UNITS = SvgAttribute.keyword("maskContentUnits", Units.values());
    public static final SvgAttribute<Units> MASK_UNITS = SvgAttribute.keyword("maskUnits", Units.values());
    public static final SvgAttribute<Double> MATHEMATICAL = SvgAttribute.number("mathematical");
    public static final SvgAttribute<String> MAX = SvgAttribute.text("max");
    public static final SvgAttribute<String> MEDIA_CHARACTER_ENCODING = SvgAttribute.text("mediaCharacterEncoding");
    public static final SvgAttribute<String> MEDIA_CONTENT_ENCODINGS = SvgAttribute.text("mediaContentEncodings");
    public static final SvgAttribute<Double> MEDIA_SIZE = SvgAttribute.number("mediaSize");
    public static final SvgAttribute<String> MEDIA_TIME = SvgAttribute.text("mediaTime");
    public static final SvgAttribute<String> MIN = SvgAttribute.text("min");
    public static final SvgAttribute<BlendMode> MODE = SvgAttribute.keyword("mode", BlendMode.values());
    public static final SvgAttribute<MorphologyOperator> MORPHOLOGY_OPERATOR = SvgAttribute.keyword("operator", MorphologyOperator.values());
    public static final SvgAttribute<String> MOTION_ROTATE = SvgAttribute.text("rotate");
    public static final SvgAttribute<String> NAV_DOWN = SvgAttribute.text("nav-down");
    public static final SvgAttribute<String> NAV_DOWN_LEFT = SvgAttribute.text("nav-down-left");
    public static final SvgAttribute<String> NAV_DOWN_RIGHT = SvgAttribute.text("nav-down-right");
    public static final SvgAttribute<String> NAV_LEFT = SvgAttribute.text("nav-left");
    public static final SvgAttribute<String> NAV_NEXT = SvgAttribute.text("nav-next");
    public static final SvgAttribute<String> NAV_PREV = SvgAttribute.text("nav-prev");
    public static final SvgAttribute<String> NAV_RIGHT = SvgAttribute.text("nav-right");
    public static final SvgAttribute<String> NAV_UP = SvgAttribute.text("nav-up");
    public static final SvgAttribute<String> NAV_UP_LEFT = SvgAttribute.text("nav-up-left");
    public static final SvgAttribute<String> NAV_UP_RIGHT = SvgAttribute.text("nav-up-right");
    public static final SvgAttribute<Double> NUM_OCTAVES = SvgAttribute.number("numOctaves");
    public static final SvgAttribute<String> OBSERVER = SvgAttribute.text("observer");
    public static final SvgAttribute<Double> OFFSET = SvgAttribute.length("offset");
    public static final SvgAttribute<Double> OPACITY = SvgAttribute.number("opacity");
    public static final SvgAttribute<List<Double>> ORDER = SvgAttribute.numbers("order", " ");
    public static final SvgAttribute<SvgOrient> ORIENT = SvgAttribute.value("orient", SvgOrient::parse);
    public static final SvgAttribute<String> ORIGIN = SvgAttribute.text("origin");
    public static final SvgAttribute<Overflow> OVERFLOW = SvgAttribute.keyword("overflow", Overflow.values());
    public static final SvgAttribute<Overlay> OVERLAY = SvgAttribute.keyword("overlay", Overlay.values());
    public static final SvgAttribute<Double> OVERLINE_POSITION = SvgAttribute.number("overline-position");
    public static final SvgAttribute<Double> OVERLINE_THICKNESS = SvgAttribute.number("overline-thickness");
    public static final SvgAttribute<String> PANOSE_1 = SvgAttribute.text("panose-1");
    public static final SvgAttribute<Path> PATH = SvgAttribute.path("path");
    public static final SvgAttribute<Double> PATH_LENGTH = SvgAttribute.number("pathLength");
    public static final SvgAttribute<Units> PATTERN_CONTENT_UNITS = SvgAttribute.keyword("patternContentUnits", Units.values());
    public static final SvgAttribute<SvgTransform> PATTERN_TRANSFORM = SvgAttribute.value("patternTransform", SvgTransform::parse);
    public static final SvgAttribute<Units> PATTERN_UNITS = SvgAttribute.keyword("patternUnits", Units.values());
    public static final SvgAttribute<Phase> PHASE = SvgAttribute.keyword("phase", Phase.values());
    public static final SvgAttribute<PlaybackOrder> PLAYBACK_ORDER = SvgAttribute.keyword("playbackOrder", PlaybackOrder.values());
    public static final SvgAttribute<PointerEvents> POINTER_EVENTS = SvgAttribute.keyword("pointer-events", PointerEvents.values());
    public static final SvgAttribute<SvgPoints> POINTS = SvgAttribute.value("points", SvgPoints::parse);
    public static final SvgAttribute<Double> POINTS_AT_X = SvgAttribute.number("pointsAtX");
    public static final SvgAttribute<Double> POINTS_AT_Y = SvgAttribute.number("pointsAtY");
    public static final SvgAttribute<Double> POINTS_AT_Z = SvgAttribute.number("pointsAtZ");
    public static final SvgAttribute<Boolean> PRESERVE_ALPHA = SvgAttribute.flag("preserveAlpha");
    public static final SvgAttribute<SvgAspectRatio> PRESERVE_ASPECT_RATIO = SvgAttribute.value("preserveAspectRatio", SvgAspectRatio::parse);
    public static final SvgAttribute<Units> PRIMITIVE_UNITS = SvgAttribute.keyword("primitiveUnits", Units.values());
    public static final SvgAttribute<Propagate> PROPAGATE = SvgAttribute.keyword("propagate", Propagate.values());
    public static final SvgAttribute<String> PROPERTY = SvgAttribute.text("property");
    public static final SvgAttribute<Double> R = SvgAttribute.length("r");
    public static final SvgAttribute<List<Double>> RADIUS = SvgAttribute.numbers("radius", " ");
    public static final SvgAttribute<Double> REF_X = SvgAttribute.length("refX");
    public static final SvgAttribute<Double> REF_Y = SvgAttribute.length("refY");
    public static final SvgAttribute<String> REL = SvgAttribute.text("rel");
    public static final SvgAttribute<String> REPEAT_COUNT = SvgAttribute.text("repeatCount");
    public static final SvgAttribute<String> REPEAT_DUR = SvgAttribute.text("repeatDur");
    public static final SvgAttribute<List<String>> REQUIRED_EXTENSIONS = SvgAttribute.texts("requiredExtensions", " ");
    public static final SvgAttribute<List<String>> REQUIRED_FEATURES = SvgAttribute.texts("requiredFeatures", " ");
    public static final SvgAttribute<List<String>> REQUIRED_FONTS = SvgAttribute.texts("requiredFonts", ", ");
    public static final SvgAttribute<List<String>> REQUIRED_FORMATS = SvgAttribute.texts("requiredFormats", " ");
    public static final SvgAttribute<String> RESOURCE = SvgAttribute.text("resource");
    public static final SvgAttribute<Restart> RESTART = SvgAttribute.keyword("restart", Restart.values());
    public static final SvgAttribute<String> RESULT = SvgAttribute.text("result");
    public static final SvgAttribute<String> REV = SvgAttribute.text("rev");
    public static final SvgAttribute<String> ROLE = SvgAttribute.text("role");
    public static final SvgAttribute<SvgLength> ROOT_HEIGHT = SvgAttribute.value("height", SvgLength::parse);
    public static final SvgAttribute<SvgLength> ROOT_WIDTH = SvgAttribute.value("width", SvgLength::parse);
    public static final SvgAttribute<List<Double>> ROTATE = SvgAttribute.numbers("rotate", ",");
    public static final SvgAttribute<Double> RX = SvgAttribute.length("rx");
    public static final SvgAttribute<Double> RY = SvgAttribute.length("ry");
    public static final SvgAttribute<Double> SCALE = SvgAttribute.number("scale");
    public static final SvgAttribute<Double> SEED = SvgAttribute.number("seed");
    public static final SvgAttribute<ShapeRendering> SHAPE_RENDERING = SvgAttribute.keyword("shape-rendering", ShapeRendering.values());
    public static final SvgAttribute<Double> SLOPE = SvgAttribute.number("slope");
    public static final SvgAttribute<String> SNAPSHOT_TIME = SvgAttribute.text("snapshotTime");
    public static final SvgAttribute<IColor> SOLID_COLOR = SvgAttribute.value("solid-color", IColor::of);
    public static final SvgAttribute<Double> SOLID_OPACITY = SvgAttribute.number("solid-opacity");
    public static final SvgAttribute<Double> SPECULAR_CONSTANT = SvgAttribute.number("specularConstant");
    public static final SvgAttribute<Double> SPECULAR_EXPONENT = SvgAttribute.number("specularExponent");
    public static final SvgAttribute<SpreadMethod> SPREAD_METHOD = SvgAttribute.keyword("spreadMethod", SpreadMethod.values());
    public static final SvgAttribute<Double> START_OFFSET = SvgAttribute.length("startOffset");
    public static final SvgAttribute<List<Double>> STD_DEVIATION = SvgAttribute.numbers("stdDeviation", " ");
    public static final SvgAttribute<Double> STEMH = SvgAttribute.number("stemh");
    public static final SvgAttribute<Double> STEMV = SvgAttribute.number("stemv");
    public static final SvgAttribute<StitchTiles> STITCH_TILES = SvgAttribute.keyword("stitchTiles", StitchTiles.values());
    public static final SvgAttribute<IColor> STOP_COLOR = SvgAttribute.value("stop-color", IColor::of);
    public static final SvgAttribute<Double> STOP_OPACITY = SvgAttribute.number("stop-opacity");
    public static final SvgAttribute<Double> STRIKETHROUGH_POSITION = SvgAttribute.number("strikethrough-position");
    public static final SvgAttribute<Double> STRIKETHROUGH_THICKNESS = SvgAttribute.number("strikethrough-thickness");
    public static final SvgAttribute<IPaint> STROKE = SvgAttribute.value("stroke", IPaint::of);
    public static final SvgAttribute<List<Double>> STROKE_DASHARRAY = SvgAttribute.numbers("stroke-dasharray", ",");
    public static final SvgAttribute<Double> STROKE_DASHOFFSET = SvgAttribute.length("stroke-dashoffset");
    public static final SvgAttribute<LineCap> STROKE_LINECAP = SvgAttribute.keyword("stroke-linecap", LineCap.values());
    public static final SvgAttribute<LineJoin> STROKE_LINEJOIN = SvgAttribute.keyword("stroke-linejoin", LineJoin.values());
    public static final SvgAttribute<Double> STROKE_MITERLIMIT = SvgAttribute.number("stroke-miterlimit");
    public static final SvgAttribute<Double> STROKE_OPACITY = SvgAttribute.number("stroke-opacity");
    public static final SvgAttribute<Double> STROKE_WIDTH = SvgAttribute.length("stroke-width");
    /** CSS declarations, see {@link CssDeclarations}. Not in SVG Tiny. */
    public static final SvgAttribute<String> STYLE = SvgAttribute.text("style");
    public static final SvgAttribute<Double> SURFACE_SCALE = SvgAttribute.number("surfaceScale");
    public static final SvgAttribute<SyncBehavior> SYNC_BEHAVIOR = SvgAttribute.keyword("syncBehavior", SyncBehavior.values());
    public static final SvgAttribute<SyncBehaviorDefault> SYNC_BEHAVIOR_DEFAULT = SvgAttribute.keyword("syncBehaviorDefault", SyncBehaviorDefault.values());
    public static final SvgAttribute<Boolean> SYNC_MASTER = SvgAttribute.flag("syncMaster");
    public static final SvgAttribute<String> SYNC_TOLERANCE = SvgAttribute.text("syncTolerance");
    public static final SvgAttribute<String> SYNC_TOLERANCE_DEFAULT = SvgAttribute.text("syncToleranceDefault");
    public static final SvgAttribute<List<String>> SYSTEM_LANGUAGE = SvgAttribute.texts("systemLanguage", ", ");
    public static final SvgAttribute<List<Double>> TABLE_VALUES = SvgAttribute.numbers("tableValues", " ");
    public static final SvgAttribute<String> TARGET = SvgAttribute.text("target");
    public static final SvgAttribute<Double> TARGET_X = SvgAttribute.number("targetX");
    public static final SvgAttribute<Double> TARGET_Y = SvgAttribute.number("targetY");
    public static final SvgAttribute<TextAlign> TEXT_ALIGN = SvgAttribute.keyword("text-align", TextAlign.values());
    public static final SvgAttribute<TextAnchor> TEXT_ANCHOR = SvgAttribute.keyword("text-anchor", TextAnchor.values());
    public static final SvgAttribute<List<TextDecoration>> TEXT_DECORATION = SvgAttribute.keywords("text-decoration", " ", TextDecoration.values());
    public static final SvgAttribute<Double> TEXT_LENGTH = SvgAttribute.length("textLength");
    public static final SvgAttribute<TextRendering> TEXT_RENDERING = SvgAttribute.keyword("text-rendering", TextRendering.values());
    public static final SvgAttribute<TimelineBegin> TIMELINE_BEGIN = SvgAttribute.keyword("timelineBegin", TimelineBegin.values());
    public static final SvgAttribute<TimingFill> TIMING_FILL = SvgAttribute.keyword("fill", TimingFill.values());
    public static final SvgAttribute<String> TO = SvgAttribute.text("to");
    public static final SvgAttribute<TransferType> TRANSFER_TYPE = SvgAttribute.keyword("type", TransferType.values());
    public static final SvgAttribute<SvgTransform> TRANSFORM = SvgAttribute.value("transform", SvgTransform::parse);
    public static final SvgAttribute<TransformBehavior> TRANSFORM_BEHAVIOR = SvgAttribute.keyword("transformBehavior", TransformBehavior.values());
    public static final SvgAttribute<AnimatedTransform> TRANSFORM_TYPE = SvgAttribute.keyword("type", AnimatedTransform.values());
    public static final SvgAttribute<TurbulenceType> TURBULENCE_TYPE = SvgAttribute.keyword("type", TurbulenceType.values());
    public static final SvgAttribute<String> TYPE = SvgAttribute.text("type");
    public static final SvgAttribute<String> TYPEOF = SvgAttribute.text("typeof");
    public static final SvgAttribute<String> U1 = SvgAttribute.text("u1");
    public static final SvgAttribute<String> U2 = SvgAttribute.text("u2");
    public static final SvgAttribute<Double> UNDERLINE_POSITION = SvgAttribute.number("underline-position");
    public static final SvgAttribute<Double> UNDERLINE_THICKNESS = SvgAttribute.number("underline-thickness");
    public static final SvgAttribute<String> UNICODE = SvgAttribute.text("unicode");
    public static final SvgAttribute<UnicodeBidi> UNICODE_BIDI = SvgAttribute.keyword("unicode-bidi", UnicodeBidi.values());
    public static final SvgAttribute<String> UNICODE_RANGE = SvgAttribute.text("unicode-range");
    public static final SvgAttribute<Double> UNITS_PER_EM = SvgAttribute.number("units-per-em");
    public static final SvgAttribute<List<String>> VALUES = SvgAttribute.texts("values", ";");
    public static final SvgAttribute<VectorEffect> VECTOR_EFFECT = SvgAttribute.keyword("vector-effect", VectorEffect.values());
    public static final SvgAttribute<Version> VERSION = SvgAttribute.keyword("version", Version.values());
    public static final SvgAttribute<IPaint> VIEWPORT_FILL = SvgAttribute.value("viewport-fill", IPaint::of);
    public static final SvgAttribute<Double> VIEWPORT_FILL_OPACITY = SvgAttribute.number("viewport-fill-opacity");
    public static final SvgAttribute<SvgViewBox> VIEW_BOX = SvgAttribute.value("viewBox", SvgViewBox::parse);
    public static final SvgAttribute<Visibility> VISIBILITY = SvgAttribute.keyword("visibility", Visibility.values());
    public static final SvgAttribute<Double> WIDTH = SvgAttribute.length("width");
    public static final SvgAttribute<String> WIDTHS = SvgAttribute.text("widths");
    public static final SvgAttribute<Double> X = SvgAttribute.length("x");
    public static final SvgAttribute<Double> X1 = SvgAttribute.length("x1");
    public static final SvgAttribute<Double> X2 = SvgAttribute.length("x2");
    public static final SvgAttribute<XLinkActuate> XLINK_ACTUATE = SvgAttribute.keyword("xlink:actuate", XLinkActuate.values());
    public static final SvgAttribute<String> XLINK_ARCROLE = SvgAttribute.text("xlink:arcrole");
    public static final SvgAttribute<String> XLINK_HREF = SvgAttribute.text("xlink:href");
    public static final SvgAttribute<String> XLINK_ROLE = SvgAttribute.text("xlink:role");
    public static final SvgAttribute<XLinkShow> XLINK_SHOW = SvgAttribute.keyword("xlink:show", XLinkShow.values());
    public static final SvgAttribute<String> XLINK_TITLE = SvgAttribute.text("xlink:title");
    public static final SvgAttribute<String> XLINK_TYPE = SvgAttribute.text("xlink:type");
    public static final SvgAttribute<String> XML_BASE = SvgAttribute.text("xml:base");
    public static final SvgAttribute<String> XML_ID = SvgAttribute.text("xml:id");
    public static final SvgAttribute<String> XML_LANG = SvgAttribute.text("xml:lang");
    public static final SvgAttribute<XmlSpace> XML_SPACE = SvgAttribute.keyword("xml:space", XmlSpace.values());
    public static final SvgAttribute<ChannelSelector> X_CHANNEL_SELECTOR = SvgAttribute.keyword("xChannelSelector", ChannelSelector.values());
    public static final SvgAttribute<Double> X_HEIGHT = SvgAttribute.number("x-height");
    public static final SvgAttribute<List<Double>> X_LIST = SvgAttribute.numbers("x", ",");
    public static final SvgAttribute<Double> Y = SvgAttribute.length("y");
    public static final SvgAttribute<Double> Y1 = SvgAttribute.length("y1");
    public static final SvgAttribute<Double> Y2 = SvgAttribute.length("y2");
    public static final SvgAttribute<ChannelSelector> Y_CHANNEL_SELECTOR = SvgAttribute.keyword("yChannelSelector", ChannelSelector.values());
    public static final SvgAttribute<List<Double>> Y_LIST = SvgAttribute.numbers("y", ",");
    public static final SvgAttribute<Double> Z = SvgAttribute.number("z");
    public static final SvgAttribute<ZoomAndPan> ZOOM_AND_PAN = SvgAttribute.keyword("zoomAndPan", ZoomAndPan.values());

    private static final SvgAttribute<?>[] ALL = {
            ABOUT, ACCENT_HEIGHT, ACCUMULATE, ADDITIVE, ALPHABETIC, AMPLITUDE, ARABIC_FORM, ASCENT,
            ATTRIBUTE_NAME, ATTRIBUTE_TYPE, AUDIO_LEVEL, AZIMUTH, BANDWIDTH, BASE_FREQUENCY, BASE_PROFILE, BBOX,
            BEGIN, BIAS, BUFFERED_RENDERING, BY, CALC_MODE, CAP_HEIGHT, CLASS, CLIP_PATH,
            CLIP_PATH_UNITS, CLIP_RULE, COLOR, COLOR_INTERPOLATION_FILTERS, COLOR_MATRIX_TYPE, COLOR_MATRIX_VALUES, COLOR_RENDERING, COMPOSITE_OPERATOR,
            CONTENT, CONTENT_SCRIPT_TYPE, CX, CY, D, DATATYPE, DEFAULT_ACTION, DESCENT,
            DIFFUSE_CONSTANT, DIRECTION, DISPLAY, DISPLAY_ALIGN, DIVISOR, DUR, DX, DX_LIST,
            DY, DY_LIST, EDGE_MODE, EDITABLE, ELEVATION, END, EVENT, EV_EVENT,
            EXPONENT, EXTERNAL_RESOURCES_REQUIRED, FACE_FONT_STYLE, FACE_FONT_VARIANT, FACE_FONT_WEIGHT, FILL, FILL_OPACITY, FILL_RULE,
            FILTER, FILTER_UNITS, FLOOD_COLOR, FLOOD_OPACITY, FOCUSABLE, FOCUS_HIGHLIGHT, FONT_FAMILY, FONT_SIZE,
            FONT_STRETCH, FONT_STYLE, FONT_VARIANT, FONT_WEIGHT, FR, FROM, FX, FY,
            G1, G2, GLYPH_NAME, GRADIENT_TRANSFORM, GRADIENT_UNITS, HANDLER, HANGING, HEIGHT,
            HORIZ_ADV_X, HORIZ_ORIGIN_X, ID, IDEOGRAPHIC, IMAGE_RENDERING, IN, IN2, INITIAL_VISIBILITY,
            INTERCEPT, K, K1, K2, K3, K4, KERNEL_MATRIX, KERNEL_UNIT_LENGTH,
            KEY_POINTS, KEY_SPLINES, KEY_TIMES, LANG, LENGTH_ADJUST, LIGHTING_COLOR, LIMITING_CONE_ANGLE, LINE_INCREMENT,
            MARKER_END, MARKER_HEIGHT, MARKER_MID, MARKER_START, MARKER_UNITS, MARKER_WIDTH, MASK, MASK_CONTENT_UNITS,
            MASK_UNITS, MATHEMATICAL, MAX, MEDIA_CHARACTER_ENCODING, MEDIA_CONTENT_ENCODINGS, MEDIA_SIZE, MEDIA_TIME, MIN,
            MODE, MORPHOLOGY_OPERATOR, MOTION_ROTATE, NAV_DOWN, NAV_DOWN_LEFT, NAV_DOWN_RIGHT, NAV_LEFT, NAV_NEXT,
            NAV_PREV, NAV_RIGHT, NAV_UP, NAV_UP_LEFT, NAV_UP_RIGHT, NUM_OCTAVES, OBSERVER, OFFSET,
            OPACITY, ORDER, ORIENT, ORIGIN, OVERFLOW, OVERLAY, OVERLINE_POSITION, OVERLINE_THICKNESS,
            PANOSE_1, PATH, PATH_LENGTH, PATTERN_CONTENT_UNITS, PATTERN_TRANSFORM, PATTERN_UNITS, PHASE, PLAYBACK_ORDER,
            POINTER_EVENTS, POINTS, POINTS_AT_X, POINTS_AT_Y, POINTS_AT_Z, PRESERVE_ALPHA, PRESERVE_ASPECT_RATIO, PRIMITIVE_UNITS,
            PROPAGATE, PROPERTY, R, RADIUS, REF_X, REF_Y, REL, REPEAT_COUNT,
            REPEAT_DUR, REQUIRED_EXTENSIONS, REQUIRED_FEATURES, REQUIRED_FONTS, REQUIRED_FORMATS, RESOURCE, RESTART, RESULT,
            REV, ROLE, ROOT_HEIGHT, ROOT_WIDTH, ROTATE, RX, RY, SCALE,
            SEED, SHAPE_RENDERING, SLOPE, SNAPSHOT_TIME, SOLID_COLOR, SOLID_OPACITY, SPECULAR_CONSTANT, SPECULAR_EXPONENT,
            SPREAD_METHOD, START_OFFSET, STD_DEVIATION, STEMH, STEMV, STITCH_TILES, STOP_COLOR, STOP_OPACITY, STRIKETHROUGH_POSITION,
            STRIKETHROUGH_THICKNESS, STROKE, STROKE_DASHARRAY, STROKE_DASHOFFSET, STROKE_LINECAP, STROKE_LINEJOIN, STROKE_MITERLIMIT, STROKE_OPACITY,
            STROKE_WIDTH, STYLE, SURFACE_SCALE, SYNC_BEHAVIOR, SYNC_BEHAVIOR_DEFAULT, SYNC_MASTER, SYNC_TOLERANCE, SYNC_TOLERANCE_DEFAULT, SYSTEM_LANGUAGE,
            TABLE_VALUES, TARGET, TARGET_X, TARGET_Y, TEXT_ALIGN, TEXT_ANCHOR, TEXT_DECORATION, TEXT_LENGTH,
            TEXT_RENDERING, TIMELINE_BEGIN, TIMING_FILL, TO, TRANSFER_TYPE, TRANSFORM, TRANSFORM_BEHAVIOR, TRANSFORM_TYPE,
            TURBULENCE_TYPE, TYPE, TYPEOF, U1, U2, UNDERLINE_POSITION, UNDERLINE_THICKNESS, UNICODE,
            UNICODE_BIDI, UNICODE_RANGE, UNITS_PER_EM, VALUES, VECTOR_EFFECT, VERSION, VIEWPORT_FILL, VIEWPORT_FILL_OPACITY,
            VIEW_BOX, VISIBILITY, WIDTH, WIDTHS, X, X1, X2, XLINK_ACTUATE,
            XLINK_ARCROLE, XLINK_HREF, XLINK_ROLE, XLINK_SHOW, XLINK_TITLE, XLINK_TYPE, XML_BASE, XML_ID,
            XML_LANG, XML_SPACE, X_CHANNEL_SELECTOR, X_HEIGHT, X_LIST, Y, Y1, Y2,
            Y_CHANNEL_SELECTOR, Y_LIST, Z, ZOOM_AND_PAN,
    };
    private static final Map<String, List<SvgAttribute<?>>> BY_NAME = new HashMap<>();
    private static final Set<String> TIMED = new HashSet<>(Arrays.asList("animate", "animateColor", "animateMotion",
            "animateTransform", "set", "animation", "audio", "video"));

    static {
        for (SvgAttribute<?> attribute : ALL) {
            BY_NAME.computeIfAbsent(attribute.name(), n -> new ArrayList<>()).add(attribute);
        }
    }

    /**
     * The attribute of this catalog that an element with this tag has under this name, or null if it has none: for
     * names that several attributes share, such as {@code fill} of shapes and of animations, the one of that element.
     */
    public static SvgAttribute<?> of(String tag, String name) {
        if (!SvgSpec.attributes(SvgProfile.EXTENDED, tag).contains(name)) {
            return null;
        }
        List<SvgAttribute<?>> candidates = BY_NAME.get(name);
        if (candidates == null) {
            return null;
        }
        return candidates.size() == 1 ? candidates.get(0) : shared(tag, name);
    }

    private static SvgAttribute<?> shared(String tag, String name) {
        switch (name) {
            case "fill":
                return TIMED.contains(tag) ? TIMING_FILL : FILL;
            case "font-style":
                return tag.equals("font-face") ? FACE_FONT_STYLE : FONT_STYLE;
            case "font-variant":
                return tag.equals("font-face") ? FACE_FONT_VARIANT : FONT_VARIANT;
            case "font-weight":
                return tag.equals("font-face") ? FACE_FONT_WEIGHT : FONT_WEIGHT;
            case "width":
                return tag.equals("svg") ? ROOT_WIDTH : WIDTH;
            case "height":
                return tag.equals("svg") ? ROOT_HEIGHT : HEIGHT;
            case "operator":
                return tag.equals("feMorphology") ? MORPHOLOGY_OPERATOR : COMPOSITE_OPERATOR;
            case "rotate":
                return tag.equals("animateMotion") ? MOTION_ROTATE : ROTATE;
            case "values":
                return tag.equals("feColorMatrix") ? COLOR_MATRIX_VALUES : VALUES;
            case "x":
                return tag.equals("text") || tag.equals("tspan") ? X_LIST : X;
            case "y":
                return tag.equals("text") || tag.equals("tspan") ? Y_LIST : Y;
            case "dx":
                return tag.equals("text") || tag.equals("tspan") ? DX_LIST : DX;
            case "dy":
                return tag.equals("text") || tag.equals("tspan") ? DY_LIST : DY;
            case "type":
                if (tag.startsWith("feFunc")) {
                    return TRANSFER_TYPE;
                }
                switch (tag) {
                    case "animateTransform":
                        return TRANSFORM_TYPE;
                    case "feColorMatrix":
                        return COLOR_MATRIX_TYPE;
                    case "feTurbulence":
                        return TURBULENCE_TYPE;
                    default:
                        return TYPE;
                }
            default:
                throw new IllegalStateException("the catalog has several " + name);
        }
    }
}
