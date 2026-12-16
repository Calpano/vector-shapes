package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.ICharacterContent;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IMediaProperties;

/** The title of the parent element, often shown as a tooltip. */
public final class SvgTitle extends SvgElement<SvgTitle>
        implements IConditional<SvgTitle>, IMediaProperties<SvgTitle>, ICharacterContent<SvgTitle> {

    public SvgTitle() {
        super("title");
    }

    @Override
    SvgTitle create() {
        return new SvgTitle();
    }
}
