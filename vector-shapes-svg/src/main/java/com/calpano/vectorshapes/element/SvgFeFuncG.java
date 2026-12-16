package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.ITransferFunction;

/** Changes the green channel. */
public final class SvgFeFuncG extends SvgElement<SvgFeFuncG>
        implements ITransferFunction<SvgFeFuncG> {

    public SvgFeFuncG() {
        super("feFuncG");
    }

    @Override
    SvgFeFuncG create() {
        return new SvgFeFuncG();
    }
}
