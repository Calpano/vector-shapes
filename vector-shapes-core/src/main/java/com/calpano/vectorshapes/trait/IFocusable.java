package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.NavDirection;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.value.Keywords.FocusHighlight;
import com.calpano.vectorshapes.value.Keywords.Focusable;

/** An element that can have the focus. */
public interface IFocusable<S extends IElement<S>> extends IElement<S> {

    /** Whether it can get the focus. Null if not set. */
    default Focusable focusable() {
        return get(SvgAttributes.FOCUSABLE);
    }

    /** Whether it can get the focus. */
    default S focusable(Focusable value) {
        return set(SvgAttributes.FOCUSABLE, value);
    }

    /** Whether the focus is shown. Null if not set. */
    default FocusHighlight focusHighlight() {
        return get(SvgAttributes.FOCUS_HIGHLIGHT);
    }

    /** Whether the focus is shown. */
    default S focusHighlight(FocusHighlight value) {
        return set(SvgAttributes.FOCUS_HIGHLIGHT, value);
    }

    /** Whether it can get the focus. */
    default S focusable(boolean value) {
        return focusable(value ? Focusable.TRUE : Focusable.FALSE);
    }

    /** Where the focus goes from here: {@code auto}, {@code self} or {@code url(#id)}. Null if not set. */
    default String nav(NavDirection direction) {
        return get(direction.attribute());
    }

    /** Where the focus goes from here: {@code auto}, {@code self} or {@code url(#id)}. */
    default S nav(NavDirection direction, String target) {
        return set(direction.attribute(), target);
    }

    /** Moves the focus from here to an element, which must have an id already. */
    default S nav(NavDirection direction, SvgElement<?> target) {
        return nav(direction, "url(" + References.iri(target.id()) + ")");
    }
}
