package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IAspectRatio;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IMediaProperties;
import com.calpano.vectorshapes.trait.IPositioned;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ISized;
import com.calpano.vectorshapes.trait.ISynchronized;
import com.calpano.vectorshapes.trait.ITimed;
import com.calpano.vectorshapes.trait.ITransformable;
import com.calpano.vectorshapes.value.Keywords.InitialVisibility;

/** Another SVG document, with a timeline of its own. */
public final class SvgAnimation extends SvgElement<SvgAnimation>
        implements ITimed<SvgAnimation>, ISynchronized<SvgAnimation>, IConditional<SvgAnimation>, IFocusable<SvgAnimation>, ITransformable<SvgAnimation>, ILinking<SvgAnimation>, IExternal<SvgAnimation>, IMediaProperties<SvgAnimation>, IPositioned<SvgAnimation>, ISized<SvgAnimation>, IAspectRatio<SvgAnimation>, IDescribed<SvgAnimation>, IScripted<SvgAnimation>, IAnimatable<SvgAnimation> {

    public SvgAnimation() {
        super("animation");
    }

    @Override
    SvgAnimation create() {
        return new SvgAnimation();
    }

    /** Whether it is shown before it starts. Null if not set. */
    public InitialVisibility initialVisibility() {
        return get(SvgAttributes.INITIAL_VISIBILITY);
    }

    /** Whether it is shown before it starts. */
    public SvgAnimation initialVisibility(InitialVisibility value) {
        return set(SvgAttributes.INITIAL_VISIBILITY, value);
    }
}
