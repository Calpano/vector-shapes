package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IPositioned;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ITransformable;

/** Shows another element once more, at an offset. */
public final class SvgUse extends SvgElement<SvgUse>
        implements IExternal<SvgUse>, IConditional<SvgUse>, IFocusable<SvgUse>, ITransformable<SvgUse>, ILinking<SvgUse>, IProperties<SvgUse>, IEffects<SvgUse>, IPositioned<SvgUse>, IDescribed<SvgUse>, IScripted<SvgUse>, IAnimatable<SvgUse>, IMarked<SvgUse> {

    public SvgUse() {
        super("use");
    }

    @Override
    SvgUse create() {
        return new SvgUse();
    }
}
