package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IConditional;

/** A line break in a {@code textArea}. */
public final class SvgTbreak extends SvgElement<SvgTbreak>
        implements IConditional<SvgTbreak> {

    public SvgTbreak() {
        super("tbreak");
    }

    @Override
    SvgTbreak create() {
        return new SvgTbreak();
    }
}
