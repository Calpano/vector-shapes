package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.value.SvgPathData;

import java.util.List;
import java.util.function.Consumer;

/** The outline of a character. */
public final class SvgGlyph extends SvgElement<SvgGlyph>
        implements IDescribed<SvgGlyph> {

    public SvgGlyph() {
        super("glyph");
    }

    @Override
    SvgGlyph create() {
        return new SvgGlyph();
    }

    /** The characters it stands for. Null if not set. */
    public String unicode() {
        return get(SvgAttributes.UNICODE);
    }

    /** The characters it stands for. */
    public SvgGlyph unicode(String value) {
        return set(SvgAttributes.UNICODE, value);
    }

    /** Its names. Null if not set. */
    public String glyphName() {
        return get(SvgAttributes.GLYPH_NAME);
    }

    /** Its names. */
    public SvgGlyph glyphName(String value) {
        return set(SvgAttributes.GLYPH_NAME, value);
    }

    /** The outline, y pointing up. Null if not set. */
    public SvgPathData d() {
        return get(SvgAttributes.D);
    }

    /** The outline, y pointing up. */
    public SvgGlyph d(SvgPathData value) {
        return set(SvgAttributes.D, value);
    }

    /** The outline, y pointing up. Read by {@link SvgPathData#of}. */
    public SvgGlyph d(String value) throws IllegalArgumentException {
        return d(SvgPathData.of(value));
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    public SvgGlyph d(Consumer<SvgPathData> consumer) {
        SvgPathData value = get(SvgAttributes.D);
        if (value == null) {
            value = new SvgPathData();
        }
        consumer.accept(value);
        return set(SvgAttributes.D, value);
    }

    /** The advance width. Null if not set. */
    public Double horizAdvX() {
        return get(SvgAttributes.HORIZ_ADV_X);
    }

    /** The advance width. */
    public SvgGlyph horizAdvX(double value) {
        return set(SvgAttributes.HORIZ_ADV_X, value);
    }

    /** Which of the Arabic forms it is. Null if not set. */
    public String arabicForm() {
        return get(SvgAttributes.ARABIC_FORM);
    }

    /** Which of the Arabic forms it is. */
    public SvgGlyph arabicForm(String value) {
        return set(SvgAttributes.ARABIC_FORM, value);
    }

    /** The languages it is for. Null if not set. */
    public List<String> lang() {
        return get(SvgAttributes.LANG);
    }

    /** The languages it is for. */
    public SvgGlyph lang(String... values) {
        return set(SvgAttributes.LANG, List.of(values));
    }
}
