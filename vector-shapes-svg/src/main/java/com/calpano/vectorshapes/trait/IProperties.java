package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.attribute.CssDeclarations;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.FontVariations;
import com.calpano.vectorshapes.value.IColor;
import com.calpano.vectorshapes.value.IPaint;
import com.calpano.vectorshapes.value.Keywords.ColorRendering;
import com.calpano.vectorshapes.value.Keywords.Direction;
import com.calpano.vectorshapes.value.Keywords.DisplayAlign;
import com.calpano.vectorshapes.value.Keywords.FillRule;
import com.calpano.vectorshapes.value.Keywords.FontStyle;
import com.calpano.vectorshapes.value.Keywords.FontVariant;
import com.calpano.vectorshapes.value.Keywords.FontWeight;
import com.calpano.vectorshapes.value.Keywords.LineCap;
import com.calpano.vectorshapes.value.Keywords.LineJoin;
import com.calpano.vectorshapes.value.Keywords.TextAlign;
import com.calpano.vectorshapes.value.Keywords.TextAnchor;
import com.calpano.vectorshapes.value.Keywords.UnicodeBidi;
import com.calpano.vectorshapes.value.Keywords.VectorEffect;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgNumbers;
import com.calpano.vectorshapes.value.SvgPaintReference;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All properties. Except for a few, children inherit them, so a {@code g} can set them for its content. */
public interface IProperties<S extends IElement<S>> extends IMediaProperties<S> {

    /** The paint of the inside; black if neither this nor a parent sets it. Null if not set. */
    default IPaint fill() {
        return get(SvgAttributes.FILL);
    }

    /** The paint of the inside; black if neither this nor a parent sets it. */
    default S fill(IPaint value) {
        return set(SvgAttributes.FILL, value);
    }

    /** The paint of the inside; black if neither this nor a parent sets it. Read by {@link IPaint#of}. */
    default S fill(String value) {
        return set(SvgAttributes.FILL, IPaint.of(value));
    }

    /** Paints with a gradient, pattern or solidColor, which must have an id already. */
    default S fill(IPaintServer<?> server) {
        return set(SvgAttributes.FILL, new SvgPaintReference(References.iri(server.id()), null));
    }

    /** The opacity of the inside, 0 to 1. Null if not set. */
    default Double fillOpacity() {
        return get(SvgAttributes.FILL_OPACITY);
    }

    /** The opacity of the inside, 0 to 1. */
    default S fillOpacity(double value) {
        return set(SvgAttributes.FILL_OPACITY, value);
    }

    /** What counts as inside. Null if not set. */
    default FillRule fillRule() {
        return get(SvgAttributes.FILL_RULE);
    }

    /** What counts as inside. */
    default S fillRule(FillRule value) {
        return set(SvgAttributes.FILL_RULE, value);
    }

    /** The paint of the outline; none if neither this nor a parent sets it. Null if not set. */
    default IPaint stroke() {
        return get(SvgAttributes.STROKE);
    }

    /** The paint of the outline; none if neither this nor a parent sets it. */
    default S stroke(IPaint value) {
        return set(SvgAttributes.STROKE, value);
    }

    /** The paint of the outline; none if neither this nor a parent sets it. Read by {@link IPaint#of}. */
    default S stroke(String value) {
        return set(SvgAttributes.STROKE, IPaint.of(value));
    }

    /** Paints with a gradient, pattern or solidColor, which must have an id already. */
    default S stroke(IPaintServer<?> server) {
        return set(SvgAttributes.STROKE, new SvgPaintReference(References.iri(server.id()), null));
    }

    /** The width of the outline. Null if not set. */
    default Double strokeWidth() {
        return get(SvgAttributes.STROKE_WIDTH);
    }

    /** The width of the outline. */
    default S strokeWidth(double value) {
        return set(SvgAttributes.STROKE_WIDTH, value);
    }

    /** The width of the outline. */
    default S strokeWidth(SvgLength value) {
        return length(SvgAttributes.STROKE_WIDTH, value);
    }

    /** The opacity of the outline, 0 to 1. Null if not set. */
    default Double strokeOpacity() {
        return get(SvgAttributes.STROKE_OPACITY);
    }

    /** The opacity of the outline, 0 to 1. */
    default S strokeOpacity(double value) {
        return set(SvgAttributes.STROKE_OPACITY, value);
    }

    /** The ends of open outlines. Null if not set. */
    default LineCap strokeLinecap() {
        return get(SvgAttributes.STROKE_LINECAP);
    }

    /** The ends of open outlines. */
    default S strokeLinecap(LineCap value) {
        return set(SvgAttributes.STROKE_LINECAP, value);
    }

    /** The corners of the outline. Null if not set. */
    default LineJoin strokeLinejoin() {
        return get(SvgAttributes.STROKE_LINEJOIN);
    }

    /** The corners of the outline. */
    default S strokeLinejoin(LineJoin value) {
        return set(SvgAttributes.STROKE_LINEJOIN, value);
    }

    /** How long a mitered corner may get, as a multiple of the stroke width. Null if not set. */
    default Double strokeMiterlimit() {
        return get(SvgAttributes.STROKE_MITERLIMIT);
    }

    /** How long a mitered corner may get, as a multiple of the stroke width. */
    default S strokeMiterlimit(double value) {
        return set(SvgAttributes.STROKE_MITERLIMIT, value);
    }

    /** The lengths of dashes and gaps, in turn; none of them for a solid line. Null if not set. */
    default List<Double> strokeDasharray() {
        return get(SvgAttributes.STROKE_DASHARRAY);
    }

    /** The lengths of dashes and gaps, in turn; none of them for a solid line. */
    default S strokeDasharray(double... values) {
        return set(SvgAttributes.STROKE_DASHARRAY, NumberList.of(values));
    }

    /** Where in the dash pattern the outline starts. Null if not set. */
    default Double strokeDashoffset() {
        return get(SvgAttributes.STROKE_DASHOFFSET);
    }

    /** Where in the dash pattern the outline starts. */
    default S strokeDashoffset(double value) {
        return set(SvgAttributes.STROKE_DASHOFFSET, value);
    }

    /** Where in the dash pattern the outline starts. */
    default S strokeDashoffset(SvgLength value) {
        return length(SvgAttributes.STROKE_DASHOFFSET, value);
    }

    /** Whether the stroke keeps its width under transformation. Null if not set. */
    default VectorEffect vectorEffect() {
        return get(SvgAttributes.VECTOR_EFFECT);
    }

    /** Whether the stroke keeps its width under transformation. */
    default S vectorEffect(VectorEffect value) {
        return set(SvgAttributes.VECTOR_EFFECT, value);
    }

    /** What {@code currentColor} stands for. Null if not set. */
    default IColor color() {
        return get(SvgAttributes.COLOR);
    }

    /** What {@code currentColor} stands for. */
    default S color(IColor value) {
        return set(SvgAttributes.COLOR, value);
    }

    /** What {@code currentColor} stands for. Read by {@link IColor#of}. */
    default S color(String value) {
        return set(SvgAttributes.COLOR, IColor.of(value));
    }

    /** What color interpolation favors. Null if not set. */
    default ColorRendering colorRendering() {
        return get(SvgAttributes.COLOR_RENDERING);
    }

    /** What color interpolation favors. */
    default S colorRendering(ColorRendering value) {
        return set(SvgAttributes.COLOR_RENDERING, value);
    }

    /** The color of a {@code solidColor}. Null if not set. */
    default IColor solidColor() {
        return get(SvgAttributes.SOLID_COLOR);
    }

    /** The color of a {@code solidColor}. */
    default S solidColor(IColor value) {
        return set(SvgAttributes.SOLID_COLOR, value);
    }

    /** The color of a {@code solidColor}. Read by {@link IColor#of}. */
    default S solidColor(String value) {
        return set(SvgAttributes.SOLID_COLOR, IColor.of(value));
    }

    /** The opacity of a {@code solidColor}, 0 to 1. Null if not set. */
    default Double solidOpacity() {
        return get(SvgAttributes.SOLID_OPACITY);
    }

    /** The opacity of a {@code solidColor}, 0 to 1. */
    default S solidOpacity(double value) {
        return set(SvgAttributes.SOLID_OPACITY, value);
    }

    /** The color of a gradient {@code stop}. Null if not set. */
    default IColor stopColor() {
        return get(SvgAttributes.STOP_COLOR);
    }

    /** The color of a gradient {@code stop}. */
    default S stopColor(IColor value) {
        return set(SvgAttributes.STOP_COLOR, value);
    }

    /** The color of a gradient {@code stop}. Read by {@link IColor#of}. */
    default S stopColor(String value) {
        return set(SvgAttributes.STOP_COLOR, IColor.of(value));
    }

    /** The opacity of a gradient {@code stop}, 0 to 1. Null if not set. */
    default Double stopOpacity() {
        return get(SvgAttributes.STOP_OPACITY);
    }

    /** The opacity of a gradient {@code stop}, 0 to 1. */
    default S stopOpacity(double value) {
        return set(SvgAttributes.STOP_OPACITY, value);
    }

    /** Family names in order of preference, separated by commas. Null if not set. */
    default String fontFamily() {
        return get(SvgAttributes.FONT_FAMILY);
    }

    /** Family names in order of preference, separated by commas. */
    default S fontFamily(String value) {
        return set(SvgAttributes.FONT_FAMILY, value);
    }

    /** The size in user units. Null if not set. */
    default Double fontSize() {
        return get(SvgAttributes.FONT_SIZE);
    }

    /** The size in user units. */
    default S fontSize(double value) {
        return set(SvgAttributes.FONT_SIZE, value);
    }

    /** The size in user units. */
    default S fontSize(SvgLength value) {
        return length(SvgAttributes.FONT_SIZE, value);
    }

    /** Upright or slanted. Null if not set. */
    default FontStyle fontStyle() {
        return get(SvgAttributes.FONT_STYLE);
    }

    /** Upright or slanted. */
    default S fontStyle(FontStyle value) {
        return set(SvgAttributes.FONT_STYLE, value);
    }

    /** Small capitals or not. Null if not set. */
    default FontVariant fontVariant() {
        return get(SvgAttributes.FONT_VARIANT);
    }

    /** Small capitals or not. */
    default S fontVariant(FontVariant value) {
        return set(SvgAttributes.FONT_VARIANT, value);
    }

    /** How bold text is. Null if not set. */
    default FontWeight fontWeight() {
        return get(SvgAttributes.FONT_WEIGHT);
    }

    /** How bold text is. */
    default S fontWeight(FontWeight value) {
        return set(SvgAttributes.FONT_WEIGHT, value);
    }

    /**
     * How bold text is as a number from 1 to 1000, as CSS Fonts 4 has it: 400 for {@code normal}, 700 for
     * {@code bold}. Null if not set, or set to {@code bolder}, {@code lighter} or {@code inherit}.
     */
    default Double fontWeightNumber() {
        FontWeight keyword = fontWeight();
        String text = keyword == null ? textOf(SvgAttributes.FONT_WEIGHT) : keyword.keyword();
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.equals("normal")) {
            return 400.0;
        }
        if (trimmed.equals("bold")) {
            return 700.0;
        }
        return SvgNumbers.isNumber(trimmed) ? Double.valueOf(trimmed) : null;
    }

    /**
     * How bold text is, from 1 to 1000. Variable fonts take any number, such as 650; SVG Tiny and SVG 1.1 have only
     * the hundreds from 100 to 900, which {@link #fontWeight()} gives as keywords.
     *
     * @throws IllegalArgumentException if the number is not from 1 to 1000
     */
    default S fontWeightNumber(double value) throws IllegalArgumentException {
        if (!(value >= 1 && value <= 1000)) {
            throw new IllegalArgumentException("font-weight must be from 1 to 1000: " + value);
        }
        for (FontWeight keyword : FontWeight.values()) {
            if (keyword.keyword().equals(NumberFormat.DEFAULT.format(value))) {
                return fontWeight(keyword);
            }
        }
        return raw(SvgAttributes.FONT_WEIGHT, NumberFormat.DEFAULT.format(value));
    }

    /**
     * How narrow or wide text is: a keyword such as {@code condensed}, or a percentage of the normal width such as
     * {@code 75%}, which sets the width axis of a variable font. Null if not set. Not in SVG Tiny.
     */
    default String fontStretch() {
        return get(SvgAttributes.FONT_STRETCH);
    }

    /** How narrow or wide text is: a keyword such as {@code condensed}, or a percentage such as {@code 75%}. */
    default S fontStretch(String value) {
        return set(SvgAttributes.FONT_STRETCH, value);
    }

    /**
     * CSS declarations, such as {@code fill: red; stroke: blue}; they count before the attributes of the same names.
     * {@link CssDeclarations} reads and changes them. Null if not set. Not in SVG Tiny.
     */
    default String style() {
        return get(SvgAttributes.STYLE);
    }

    /** CSS declarations, such as {@code fill: red; stroke: blue}. Not in SVG Tiny. */
    default S style(String value) {
        return set(SvgAttributes.STYLE, value);
    }

    /**
     * The axes of a variable font that {@code font-variation-settings} in {@link #style()} sets, by their four-letter
     * tags, in order: {@code wght=650.0, GRAD=-50.0}. Empty for {@code normal}; null if it is not declared or cannot be
     * read.
     */
    default Map<String, Double> fontVariationSettings() {
        String style = style();
        String value = style == null ? null : CssDeclarations.value(style, FontVariations.PROPERTY);
        return value == null ? null : FontVariations.read(value);
    }

    /**
     * Sets the axes of a variable font, by their four-letter tags, in {@code style}: SVG has no attribute for them.
     * Browsers render them; librsvg does not. For weight and width, {@link #fontWeightNumber(double)} and
     * {@link #fontStretch(String)} work in more renderers. An empty map writes {@code normal}, null removes the
     * declaration.
     *
     * @throws IllegalArgumentException if a tag is not four printable ASCII characters, or a value not finite
     */
    default S fontVariationSettings(Map<String, Double> axes) throws IllegalArgumentException {
        String value = axes == null ? null : FontVariations.write(axes);
        return style(CssDeclarations.with(style(), FontVariations.PROPERTY, value));
    }

    /**
     * Sets one axis of a variable font, keeping the others in {@link #fontVariationSettings()}.
     *
     * @throws IllegalArgumentException if the tag is not four printable ASCII characters, or the value not finite
     */
    default S fontVariation(String axis, double value) throws IllegalArgumentException {
        Map<String, Double> settings = fontVariationSettings();
        Map<String, Double> axes = settings == null ? new LinkedHashMap<>() : new LinkedHashMap<>(settings);
        axes.put(axis, value);
        return fontVariationSettings(axes);
    }

    /** Which point of a line of text is at its position. Null if not set. */
    default TextAnchor textAnchor() {
        return get(SvgAttributes.TEXT_ANCHOR);
    }

    /** Which point of a line of text is at its position. */
    default S textAnchor(TextAnchor value) {
        return set(SvgAttributes.TEXT_ANCHOR, value);
    }

    /** The alignment of lines in a {@code textArea}. Null if not set. */
    default TextAlign textAlign() {
        return get(SvgAttributes.TEXT_ALIGN);
    }

    /** The alignment of lines in a {@code textArea}. */
    default S textAlign(TextAlign value) {
        return set(SvgAttributes.TEXT_ALIGN, value);
    }

    /** The vertical alignment in a {@code textArea}. Null if not set. */
    default DisplayAlign displayAlign() {
        return get(SvgAttributes.DISPLAY_ALIGN);
    }

    /** The vertical alignment in a {@code textArea}. */
    default S displayAlign(DisplayAlign value) {
        return set(SvgAttributes.DISPLAY_ALIGN, value);
    }

    /** The distance of lines in a {@code textArea}. Null if not set. */
    default Double lineIncrement() {
        return get(SvgAttributes.LINE_INCREMENT);
    }

    /** The distance of lines in a {@code textArea}. */
    default S lineIncrement(double value) {
        return set(SvgAttributes.LINE_INCREMENT, value);
    }

    /** The base writing direction. Null if not set. */
    default Direction direction() {
        return get(SvgAttributes.DIRECTION);
    }

    /** The base writing direction. */
    default S direction(Direction value) {
        return set(SvgAttributes.DIRECTION, value);
    }

    /** How {@code direction} applies to nested text. Null if not set. */
    default UnicodeBidi unicodeBidi() {
        return get(SvgAttributes.UNICODE_BIDI);
    }

    /** How {@code direction} applies to nested text. */
    default S unicodeBidi(UnicodeBidi value) {
        return set(SvgAttributes.UNICODE_BIDI, value);
    }
}
