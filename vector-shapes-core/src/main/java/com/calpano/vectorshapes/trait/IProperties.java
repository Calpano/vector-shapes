package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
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
import com.calpano.vectorshapes.value.SvgPaintReference;

import java.util.List;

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
