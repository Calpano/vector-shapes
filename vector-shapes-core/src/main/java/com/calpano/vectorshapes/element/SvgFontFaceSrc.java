package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IDescribed;

import java.util.function.Consumer;

/** Where a font comes from. */
public final class SvgFontFaceSrc extends SvgElement<SvgFontFaceSrc>
        implements IDescribed<SvgFontFaceSrc> {

    public SvgFontFaceSrc() {
        super("font-face-src");
    }

    @Override
    SvgFontFaceSrc create() {
        return new SvgFontFaceSrc();
    }

    /** Appends {@code font-face-uri} and returns it. */
    public SvgFontFaceUri addFontFaceUri() {
        return add(new SvgFontFaceUri());
    }

    /** Appends {@code font-face-uri}, hands it to the consumer, and returns it. */
    public SvgFontFaceUri addFontFaceUri(Consumer<SvgFontFaceUri> consumer) {
        return add(new SvgFontFaceUri(), consumer);
    }
}
