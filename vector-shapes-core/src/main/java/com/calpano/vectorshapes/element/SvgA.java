package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.ITextAreaContent;
import com.calpano.vectorshapes.trait.ITransformable;

/** A link around its content. */
public final class SvgA extends SvgElement<SvgA>
        implements IConditional<SvgA>, IFocusable<SvgA>, ITransformable<SvgA>, ILinking<SvgA>, IExternal<SvgA>, IProperties<SvgA>, IMarked<SvgA>, IContainer<SvgA>, ITextAreaContent<SvgA> {

    public SvgA() {
        super("a");
    }

    @Override
    SvgA create() {
        return new SvgA();
    }

    /** Where the linked document opens, {@code _blank} for instance. Null if not set. */
    public String target() {
        return get(SvgAttributes.TARGET);
    }

    /** Where the linked document opens, {@code _blank} for instance. */
    public SvgA target(String value) {
        return set(SvgAttributes.TARGET, value);
    }
}
