package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.ICharacterContent;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.ILinking;

/** Code that runs when the drawing is loaded. */
public final class SvgScript extends SvgElement<SvgScript>
        implements IExternal<SvgScript>, ILinking<SvgScript>, IDescribed<SvgScript>, ICharacterContent<SvgScript> {

    public SvgScript() {
        super("script");
    }

    @Override
    SvgScript create() {
        return new SvgScript();
    }

    /** The media type of the code. Null if not set. */
    public String type() {
        return get(SvgAttributes.TYPE);
    }

    /** The media type of the code. */
    public SvgScript type(String value) {
        return set(SvgAttributes.TYPE, value);
    }
}
