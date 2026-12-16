package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgClipPath;
import com.calpano.vectorshapes.element.SvgFilter;
import com.calpano.vectorshapes.element.SvgMask;
import com.calpano.vectorshapes.value.Keywords.FillRule;

/** An element that is painted, and can be painted differently as a whole, with all it contains. */
public interface IEffects<S extends IElement<S>> extends IOpacity<S> {

    /** What cuts the element out, as {@code url(#id)}; nothing is painted outside. Null if not set. */
    default String clipPath() {
        return get(SvgAttributes.CLIP_PATH);
    }

    /** What cuts the element out, as {@code url(#id)}; nothing is painted outside. */
    default S clipPath(String value) {
        return set(SvgAttributes.CLIP_PATH, value);
    }

    /** What cuts the element out, as {@code url(#id)}; nothing is painted outside. The target must have an id already. */
    default S clipPath(SvgClipPath target) {
        return clipPath(References.url(target.id()));
    }

    /** How the inside of an outline that crosses itself is found, for shapes in a {@code clipPath}. Null if not set. */
    default FillRule clipRule() {
        return get(SvgAttributes.CLIP_RULE);
    }

    /** How the inside of an outline that crosses itself is found, for shapes in a {@code clipPath}. */
    default S clipRule(FillRule value) {
        return set(SvgAttributes.CLIP_RULE, value);
    }

    /** What makes parts of the element translucent, as {@code url(#id)}. Null if not set. */
    default String mask() {
        return get(SvgAttributes.MASK);
    }

    /** What makes parts of the element translucent, as {@code url(#id)}. */
    default S mask(String value) {
        return set(SvgAttributes.MASK, value);
    }

    /** What makes parts of the element translucent, as {@code url(#id)}. The target must have an id already. */
    default S mask(SvgMask target) {
        return mask(References.url(target.id()));
    }

    /** What changes the painted pixels, as {@code url(#id)} or a function of CSS such as {@code blur(2px)}. Null if not set. */
    default String filter() {
        return get(SvgAttributes.FILTER);
    }

    /** What changes the painted pixels, as {@code url(#id)} or a function of CSS such as {@code blur(2px)}. */
    default S filter(String value) {
        return set(SvgAttributes.FILTER, value);
    }

    /** What changes the painted pixels, as {@code url(#id)} or a function of CSS such as {@code blur(2px)}. The target must have an id already. */
    default S filter(SvgFilter target) {
        return filter(References.url(target.id()));
    }
}
