package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.SvgViewBox;

/** An element that shows a part of user space, scaled to its size. */
public interface IViewBox<S extends IElement<S>> extends IElement<S> {

    /** The part of user space that is shown. Null if not set. */
    default SvgViewBox viewBox() {
        return get(SvgAttributes.VIEW_BOX);
    }

    /** The part of user space that is shown. */
    default S viewBox(SvgViewBox value) {
        return set(SvgAttributes.VIEW_BOX, value);
    }

    /** The part of user space that is shown. */
    default S viewBox(double minX, double minY, double width, double height) {
        return viewBox(new SvgViewBox(minX, minY, width, height));
    }
}
