package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.ITransformable;

/** A group. */
public final class SvgG extends SvgElement<SvgG>
        implements IExternal<SvgG>, IFocusable<SvgG>, IConditional<SvgG>, ITransformable<SvgG>, IProperties<SvgG>, IMarked<SvgG>, IContainer<SvgG> {

    public SvgG() {
        super("g");
    }

    @Override
    SvgG create() {
        return new SvgG();
    }
}
