package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.LengthAdjust;
import com.calpano.vectorshapes.value.Keywords.TextDecoration;
import com.calpano.vectorshapes.value.SvgLength;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Text that is fitted to a width, or has lines along it: {@code text}, {@code tspan} and {@code textPath}. Not in SVG Tiny. */
public interface ITextFit<S extends IElement<S>> extends IElement<S> {

    /** The width that the text is stretched or squeezed to, whatever the font. Null if not set. */
    default Double textLength() {
        return get(SvgAttributes.TEXT_LENGTH);
    }

    /** The width that the text is stretched or squeezed to, whatever the font. */
    default S textLength(double value) {
        return set(SvgAttributes.TEXT_LENGTH, value);
    }

    /** The width that the text is stretched or squeezed to, whatever the font. */
    default S textLength(SvgLength value) {
        return length(SvgAttributes.TEXT_LENGTH, value);
    }

    /** Whether {@code textLength} changes the glyphs too, or only the space between them. Null if not set. */
    default LengthAdjust lengthAdjust() {
        return get(SvgAttributes.LENGTH_ADJUST);
    }

    /** Whether {@code textLength} changes the glyphs too, or only the space between them. */
    default S lengthAdjust(LengthAdjust value) {
        return set(SvgAttributes.LENGTH_ADJUST, value);
    }

    /** The lines along the text. Null if not set. */
    default List<TextDecoration> textDecoration() {
        return get(SvgAttributes.TEXT_DECORATION);
    }

    /** The lines along the text: {@code NONE}, or one or more of the others. */
    default S textDecoration(TextDecoration first, TextDecoration... more) {
        List<TextDecoration> list = new ArrayList<>();
        list.add(first);
        list.addAll(Arrays.asList(more));
        return set(SvgAttributes.TEXT_DECORATION, list);
    }
}
