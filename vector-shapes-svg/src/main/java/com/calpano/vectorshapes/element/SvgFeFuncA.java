package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.ITransferFunction;

/** Changes the alpha channel. */
public final class SvgFeFuncA extends SvgElement<SvgFeFuncA>
        implements ITransferFunction<SvgFeFuncA> {

    public SvgFeFuncA() {
        super("feFuncA");
    }

    @Override
    SvgFeFuncA create() {
        return new SvgFeFuncA();
    }
}
