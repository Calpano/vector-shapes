package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IFilterInput;
import com.calpano.vectorshapes.trait.IFilterPrimitive;

import java.util.function.Consumer;

/** Changes each channel by a function of its own. */
public final class SvgFeComponentTransfer extends SvgElement<SvgFeComponentTransfer>
        implements IFilterPrimitive<SvgFeComponentTransfer>, IFilterInput<SvgFeComponentTransfer> {

    public SvgFeComponentTransfer() {
        super("feComponentTransfer");
    }

    @Override
    SvgFeComponentTransfer create() {
        return new SvgFeComponentTransfer();
    }

    /** Appends {@code feFuncR} and returns it. */
    public SvgFeFuncR addFeFuncR() {
        return add(new SvgFeFuncR());
    }

    /** Appends {@code feFuncR}, hands it to the consumer, and returns it. */
    public SvgFeFuncR addFeFuncR(Consumer<SvgFeFuncR> consumer) {
        return add(new SvgFeFuncR(), consumer);
    }

    /** Appends {@code feFuncG} and returns it. */
    public SvgFeFuncG addFeFuncG() {
        return add(new SvgFeFuncG());
    }

    /** Appends {@code feFuncG}, hands it to the consumer, and returns it. */
    public SvgFeFuncG addFeFuncG(Consumer<SvgFeFuncG> consumer) {
        return add(new SvgFeFuncG(), consumer);
    }

    /** Appends {@code feFuncB} and returns it. */
    public SvgFeFuncB addFeFuncB() {
        return add(new SvgFeFuncB());
    }

    /** Appends {@code feFuncB}, hands it to the consumer, and returns it. */
    public SvgFeFuncB addFeFuncB(Consumer<SvgFeFuncB> consumer) {
        return add(new SvgFeFuncB(), consumer);
    }

    /** Appends {@code feFuncA} and returns it. */
    public SvgFeFuncA addFeFuncA() {
        return add(new SvgFeFuncA());
    }

    /** Appends {@code feFuncA}, hands it to the consumer, and returns it. */
    public SvgFeFuncA addFeFuncA(Consumer<SvgFeFuncA> consumer) {
        return add(new SvgFeFuncA(), consumer);
    }
}
