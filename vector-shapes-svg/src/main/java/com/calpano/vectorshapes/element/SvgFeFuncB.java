package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.ITransferFunction;

/** Changes the blue channel. */
public final class SvgFeFuncB extends SvgElement<SvgFeFuncB>
        implements ITransferFunction<SvgFeFuncB> {

    public SvgFeFuncB() {
        super("feFuncB");
    }

    @Override
    SvgFeFuncB create() {
        return new SvgFeFuncB();
    }
}
