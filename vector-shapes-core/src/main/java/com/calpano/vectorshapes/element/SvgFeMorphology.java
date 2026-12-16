package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.Keywords.MorphologyOperator;

import java.util.List;

/** Makes shapes thinner or fatter. */
public final class SvgFeMorphology extends SvgElement<SvgFeMorphology>
        implements IFilterPrimitive<SvgFeMorphology>, IFilterInput<SvgFeMorphology>, IAttributeAnimatable<SvgFeMorphology> {

    public SvgFeMorphology() {
        super("feMorphology");
    }

    @Override
    SvgFeMorphology create() {
        return new SvgFeMorphology();
    }

    /** Whether thinner or fatter. Thinner if not set. Null if not set. */
    public MorphologyOperator operator() {
        return get(SvgAttributes.MORPHOLOGY_OPERATOR);
    }

    /** Whether thinner or fatter. Thinner if not set. */
    public SvgFeMorphology operator(MorphologyOperator value) {
        return set(SvgAttributes.MORPHOLOGY_OPERATOR, value);
    }

    /** By how much. One number, or one for x and one for y. Null if not set. */
    public List<Double> radius() {
        return get(SvgAttributes.RADIUS);
    }

    /** By how much. The same for x and y. */
    public SvgFeMorphology radius(double value) {
        return set(SvgAttributes.RADIUS, List.of(value));
    }

    /** By how much. */
    public SvgFeMorphology radius(double x, double y) {
        return set(SvgAttributes.RADIUS, List.of(x, y));
    }
}
