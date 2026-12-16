package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;

import java.util.function.Consumer;

/** The properties of a font. */
public final class SvgFontFace extends SvgElement<SvgFontFace>
        implements IExternal<SvgFontFace>, IDescribed<SvgFontFace> {

    public SvgFontFace() {
        super("font-face");
    }

    @Override
    SvgFontFace create() {
        return new SvgFontFace();
    }

    /** The name of the family. Null if not set. */
    public String fontFamily() {
        return get(SvgAttributes.FONT_FAMILY);
    }

    /** The name of the family. */
    public SvgFontFace fontFamily(String value) {
        return set(SvgAttributes.FONT_FAMILY, value);
    }

    /** The styles it has. Null if not set. */
    public String fontStyle() {
        return get(SvgAttributes.FACE_FONT_STYLE);
    }

    /** The styles it has. */
    public SvgFontFace fontStyle(String value) {
        return set(SvgAttributes.FACE_FONT_STYLE, value);
    }

    /** The variants it has. Null if not set. */
    public String fontVariant() {
        return get(SvgAttributes.FACE_FONT_VARIANT);
    }

    /** The variants it has. */
    public SvgFontFace fontVariant(String value) {
        return set(SvgAttributes.FACE_FONT_VARIANT, value);
    }

    /** The weights it has. Null if not set. */
    public String fontWeight() {
        return get(SvgAttributes.FACE_FONT_WEIGHT);
    }

    /** The weights it has. */
    public SvgFontFace fontWeight(String value) {
        return set(SvgAttributes.FACE_FONT_WEIGHT, value);
    }

    /** The widths it has. Null if not set. */
    public String fontStretch() {
        return get(SvgAttributes.FONT_STRETCH);
    }

    /** The widths it has. */
    public SvgFontFace fontStretch(String value) {
        return set(SvgAttributes.FONT_STRETCH, value);
    }

    /** The characters it covers. Null if not set. */
    public String unicodeRange() {
        return get(SvgAttributes.UNICODE_RANGE);
    }

    /** The characters it covers. */
    public SvgFontFace unicodeRange(String value) {
        return set(SvgAttributes.UNICODE_RANGE, value);
    }

    /** The PANOSE-1 number. Null if not set. */
    public String panose1() {
        return get(SvgAttributes.PANOSE_1);
    }

    /** The PANOSE-1 number. */
    public SvgFontFace panose1(String value) {
        return set(SvgAttributes.PANOSE_1, value);
    }

    /** The glyph widths. Null if not set. */
    public String widths() {
        return get(SvgAttributes.WIDTHS);
    }

    /** The glyph widths. */
    public SvgFontFace widths(String value) {
        return set(SvgAttributes.WIDTHS, value);
    }

    /** The box that all glyphs fit into. Null if not set. */
    public String bbox() {
        return get(SvgAttributes.BBOX);
    }

    /** The box that all glyphs fit into. */
    public SvgFontFace bbox(String value) {
        return set(SvgAttributes.BBOX, value);
    }

    /** The size of the em square. Null if not set. */
    public Double unitsPerEm() {
        return get(SvgAttributes.UNITS_PER_EM);
    }

    /** The size of the em square. */
    public SvgFontFace unitsPerEm(double value) {
        return set(SvgAttributes.UNITS_PER_EM, value);
    }

    /** The height above the baseline. Null if not set. */
    public Double ascent() {
        return get(SvgAttributes.ASCENT);
    }

    /** The height above the baseline. */
    public SvgFontFace ascent(double value) {
        return set(SvgAttributes.ASCENT, value);
    }

    /** The depth below the baseline. Null if not set. */
    public Double descent() {
        return get(SvgAttributes.DESCENT);
    }

    /** The depth below the baseline. */
    public SvgFontFace descent(double value) {
        return set(SvgAttributes.DESCENT, value);
    }

    /** The height of capitals. Null if not set. */
    public Double capHeight() {
        return get(SvgAttributes.CAP_HEIGHT);
    }

    /** The height of capitals. */
    public SvgFontFace capHeight(double value) {
        return set(SvgAttributes.CAP_HEIGHT, value);
    }

    /** The height of small letters. Null if not set. */
    public Double xHeight() {
        return get(SvgAttributes.X_HEIGHT);
    }

    /** The height of small letters. */
    public SvgFontFace xHeight(double value) {
        return set(SvgAttributes.X_HEIGHT, value);
    }

    /** The height of accents. Null if not set. */
    public Double accentHeight() {
        return get(SvgAttributes.ACCENT_HEIGHT);
    }

    /** The height of accents. */
    public SvgFontFace accentHeight(double value) {
        return set(SvgAttributes.ACCENT_HEIGHT, value);
    }

    /** The width of vertical stems. Null if not set. */
    public Double stemv() {
        return get(SvgAttributes.STEMV);
    }

    /** The width of vertical stems. */
    public SvgFontFace stemv(double value) {
        return set(SvgAttributes.STEMV, value);
    }

    /** The width of horizontal stems. Null if not set. */
    public Double stemh() {
        return get(SvgAttributes.STEMH);
    }

    /** The width of horizontal stems. */
    public SvgFontFace stemh(double value) {
        return set(SvgAttributes.STEMH, value);
    }

    /** The angle of slanted stems. Null if not set. */
    public Double slope() {
        return get(SvgAttributes.SLOPE);
    }

    /** The angle of slanted stems. */
    public SvgFontFace slope(double value) {
        return set(SvgAttributes.SLOPE, value);
    }

    /** The alphabetic baseline. Null if not set. */
    public Double alphabetic() {
        return get(SvgAttributes.ALPHABETIC);
    }

    /** The alphabetic baseline. */
    public SvgFontFace alphabetic(double value) {
        return set(SvgAttributes.ALPHABETIC, value);
    }

    /** The ideographic baseline. Null if not set. */
    public Double ideographic() {
        return get(SvgAttributes.IDEOGRAPHIC);
    }

    /** The ideographic baseline. */
    public SvgFontFace ideographic(double value) {
        return set(SvgAttributes.IDEOGRAPHIC, value);
    }

    /** The mathematical baseline. Null if not set. */
    public Double mathematical() {
        return get(SvgAttributes.MATHEMATICAL);
    }

    /** The mathematical baseline. */
    public SvgFontFace mathematical(double value) {
        return set(SvgAttributes.MATHEMATICAL, value);
    }

    /** The hanging baseline. Null if not set. */
    public Double hanging() {
        return get(SvgAttributes.HANGING);
    }

    /** The hanging baseline. */
    public SvgFontFace hanging(double value) {
        return set(SvgAttributes.HANGING, value);
    }

    /** Where underlines are. Null if not set. */
    public Double underlinePosition() {
        return get(SvgAttributes.UNDERLINE_POSITION);
    }

    /** Where underlines are. */
    public SvgFontFace underlinePosition(double value) {
        return set(SvgAttributes.UNDERLINE_POSITION, value);
    }

    /** How thick they are. Null if not set. */
    public Double underlineThickness() {
        return get(SvgAttributes.UNDERLINE_THICKNESS);
    }

    /** How thick they are. */
    public SvgFontFace underlineThickness(double value) {
        return set(SvgAttributes.UNDERLINE_THICKNESS, value);
    }

    /** Where overlines are. Null if not set. */
    public Double overlinePosition() {
        return get(SvgAttributes.OVERLINE_POSITION);
    }

    /** Where overlines are. */
    public SvgFontFace overlinePosition(double value) {
        return set(SvgAttributes.OVERLINE_POSITION, value);
    }

    /** How thick they are. Null if not set. */
    public Double overlineThickness() {
        return get(SvgAttributes.OVERLINE_THICKNESS);
    }

    /** How thick they are. */
    public SvgFontFace overlineThickness(double value) {
        return set(SvgAttributes.OVERLINE_THICKNESS, value);
    }

    /** Where strike-through lines are. Null if not set. */
    public Double strikethroughPosition() {
        return get(SvgAttributes.STRIKETHROUGH_POSITION);
    }

    /** Where strike-through lines are. */
    public SvgFontFace strikethroughPosition(double value) {
        return set(SvgAttributes.STRIKETHROUGH_POSITION, value);
    }

    /** How thick they are. Null if not set. */
    public Double strikethroughThickness() {
        return get(SvgAttributes.STRIKETHROUGH_THICKNESS);
    }

    /** How thick they are. */
    public SvgFontFace strikethroughThickness(double value) {
        return set(SvgAttributes.STRIKETHROUGH_THICKNESS, value);
    }

    /** Appends {@code font-face-src} and returns it. */
    public SvgFontFaceSrc addFontFaceSrc() {
        return add(new SvgFontFaceSrc());
    }

    /** Appends {@code font-face-src}, hands it to the consumer, and returns it. */
    public SvgFontFaceSrc addFontFaceSrc(Consumer<SvgFontFaceSrc> consumer) {
        return add(new SvgFontFaceSrc(), consumer);
    }
}
