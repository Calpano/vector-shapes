package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.ITransferFunction;

/** Changes the red channel. */
public final class SvgFeFuncR extends SvgElement<SvgFeFuncR>
        implements ITransferFunction<SvgFeFuncR> {

    public SvgFeFuncR() {
        super("feFuncR");
    }

    @Override
    SvgFeFuncR create() {
        return new SvgFeFuncR();
    }
}
