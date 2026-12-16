package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput2;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.Keywords.CompositeOperator;

/** Puts {@code in} onto {@code in2}, or cuts one by the other. */
public final class SvgFeComposite extends SvgElement<SvgFeComposite>
        implements IFilterPrimitive<SvgFeComposite>, IFilterInput2<SvgFeComposite>, IAttributeAnimatable<SvgFeComposite> {

    public SvgFeComposite() {
        super("feComposite");
    }

    @Override
    SvgFeComposite create() {
        return new SvgFeComposite();
    }

    /** How to put them together. Over if not set. Null if not set. */
    public CompositeOperator operator() {
        return get(SvgAttributes.COMPOSITE_OPERATOR);
    }

    /** How to put them together. Over if not set. */
    public SvgFeComposite operator(CompositeOperator value) {
        return set(SvgAttributes.COMPOSITE_OPERATOR, value);
    }

    /** The factor of the product of both, for {@code arithmetic}. 0 if not set. */
    public double k1() {
        return number(SvgAttributes.K1, 0);
    }

    /** The factor of the product of both, for {@code arithmetic}. */
    public SvgFeComposite k1(double value) {
        return set(SvgAttributes.K1, value);
    }

    /** The factor of {@code in}, for {@code arithmetic}. 0 if not set. */
    public double k2() {
        return number(SvgAttributes.K2, 0);
    }

    /** The factor of {@code in}, for {@code arithmetic}. */
    public SvgFeComposite k2(double value) {
        return set(SvgAttributes.K2, value);
    }

    /** The factor of {@code in2}, for {@code arithmetic}. 0 if not set. */
    public double k3() {
        return number(SvgAttributes.K3, 0);
    }

    /** The factor of {@code in2}, for {@code arithmetic}. */
    public SvgFeComposite k3(double value) {
        return set(SvgAttributes.K3, value);
    }

    /** What is added, for {@code arithmetic}. 0 if not set. */
    public double k4() {
        return number(SvgAttributes.K4, 0);
    }

    /** What is added, for {@code arithmetic}. */
    public SvgFeComposite k4(double value) {
        return set(SvgAttributes.K4, value);
    }

    /** Calculates {@code k1 * in * in2 + k2 * in + k3 * in2 + k4}. */
    public SvgFeComposite arithmetic(double k1, double k2, double k3, double k4) {
        return operator(CompositeOperator.ARITHMETIC).k1(k1).k2(k2).k3(k3).k4(k4);
    }
}
