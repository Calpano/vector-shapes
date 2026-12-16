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
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IPositioned;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ISized;
import com.calpano.vectorshapes.trait.ITransformable;

/** A raster image. */
public final class SvgImage extends SvgElement<SvgImage>
        implements IExternal<SvgImage>, IFocusable<SvgImage>, IConditional<SvgImage>, ITransformable<SvgImage>, ILinking<SvgImage>, IMediaProperties<SvgImage>, IEffects<SvgImage>, IPositioned<SvgImage>, ISized<SvgImage>, IAspectRatio<SvgImage>, IDescribed<SvgImage>, IScripted<SvgImage>, IAnimatable<SvgImage> {

    public SvgImage() {
        super("image");
    }

    @Override
    SvgImage create() {
        return new SvgImage();
    }

    /** The media type. Null if not set. */
    public String type() {
        return get(SvgAttributes.TYPE);
    }

    /** The media type. */
    public SvgImage type(String value) {
        return set(SvgAttributes.TYPE, value);
    }
}
