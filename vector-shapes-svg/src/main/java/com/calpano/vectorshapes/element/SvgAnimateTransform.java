package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatesAttribute;
import com.calpano.vectorshapes.trait.IAnimation;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.value.Keywords.AnimatedTransform;

/** Changes a transformation over time. */
public final class SvgAnimateTransform extends SvgElement<SvgAnimateTransform>
        implements IAnimation<SvgAnimateTransform>, IAnimatesAttribute<SvgAnimateTransform>, IDescribed<SvgAnimateTransform>, IScripted<SvgAnimateTransform> {

    public SvgAnimateTransform() {
        super("animateTransform");
    }

    @Override
    SvgAnimateTransform create() {
        return new SvgAnimateTransform();
    }

    /** The kind of transformation. Null if not set. */
    public AnimatedTransform type() {
        return get(SvgAttributes.TRANSFORM_TYPE);
    }

    /** The kind of transformation. */
    public SvgAnimateTransform type(AnimatedTransform value) {
        return set(SvgAttributes.TRANSFORM_TYPE, value);
    }
}
