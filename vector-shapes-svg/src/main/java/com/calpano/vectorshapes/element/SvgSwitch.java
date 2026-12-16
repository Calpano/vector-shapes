package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.ITextAreaContent;
import com.calpano.vectorshapes.trait.ITransformable;

/** Renders only the first child whose conditions hold, see {@link IConditional}. Takes what its parent takes. */
public final class SvgSwitch extends SvgElement<SvgSwitch>
        implements IExternal<SvgSwitch>, IFocusable<SvgSwitch>, IConditional<SvgSwitch>, ITransformable<SvgSwitch>, IProperties<SvgSwitch>, IMarked<SvgSwitch>, IContainer<SvgSwitch>, ITextAreaContent<SvgSwitch> {

    public SvgSwitch() {
        super("switch");
    }

    @Override
    SvgSwitch create() {
        return new SvgSwitch();
    }
}
