package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAspectRatio;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.trait.ILinking;

/** An image from elsewhere, or an element of the drawing. */
public final class SvgFeImage extends SvgElement<SvgFeImage>
        implements IFilterPrimitive<SvgFeImage>, ILinking<SvgFeImage>, IExternal<SvgFeImage>, IAspectRatio<SvgFeImage>, IAttributeAnimatable<SvgFeImage> {

    public SvgFeImage() {
        super("feImage");
    }

    @Override
    SvgFeImage create() {
        return new SvgFeImage();
    }
}
