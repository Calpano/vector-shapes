package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IMediaProperties;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ISynchronized;
import com.calpano.vectorshapes.trait.ITimed;

/** A sound. */
public final class SvgAudio extends SvgElement<SvgAudio>
        implements ITimed<SvgAudio>, ISynchronized<SvgAudio>, IConditional<SvgAudio>, ILinking<SvgAudio>, IExternal<SvgAudio>, IMediaProperties<SvgAudio>, IDescribed<SvgAudio>, IScripted<SvgAudio>, IAnimatable<SvgAudio> {

    public SvgAudio() {
        super("audio");
    }

    @Override
    SvgAudio create() {
        return new SvgAudio();
    }

    /** The media type. Null if not set. */
    public String type() {
        return get(SvgAttributes.TYPE);
    }

    /** The media type. */
    public SvgAudio type(String value) {
        return set(SvgAttributes.TYPE, value);
    }
}
