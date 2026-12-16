package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.ILinking;

/** The address of a font. */
public final class SvgFontFaceUri extends SvgElement<SvgFontFaceUri>
        implements IExternal<SvgFontFaceUri>, ILinking<SvgFontFaceUri>, IDescribed<SvgFontFaceUri> {

    public SvgFontFaceUri() {
        super("font-face-uri");
    }

    @Override
    SvgFontFaceUri create() {
        return new SvgFontFaceUri();
    }
}
