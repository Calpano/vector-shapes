package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAspectRatio;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IPaintServer;
import com.calpano.vectorshapes.trait.IPositioned;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.ISized;
import com.calpano.vectorshapes.trait.IViewBox;
import com.calpano.vectorshapes.value.Keywords.Overflow;
import com.calpano.vectorshapes.value.Keywords.Units;
import com.calpano.vectorshapes.value.SvgTransform;

import java.util.function.Consumer;

/** A paint that repeats its content as tiles. Give it a size. With {@code href} to another pattern, it takes from it all attributes it does not set itself, and the content if it has none. */
public final class SvgPattern extends SvgElement<SvgPattern>
        implements IExternal<SvgPattern>, IConditional<SvgPattern>, IProperties<SvgPattern>, IMarked<SvgPattern>, IPaintServer<SvgPattern>, ILinking<SvgPattern>, IPositioned<SvgPattern>, ISized<SvgPattern>, IViewBox<SvgPattern>, IAspectRatio<SvgPattern>, IContainer<SvgPattern> {

    public SvgPattern() {
        super("pattern");
    }

    @Override
    SvgPattern create() {
        return new SvgPattern();
    }

    /** What the coordinates and size of the tile refer to. The element's box if not set. Null if not set. */
    public Units patternUnits() {
        return get(SvgAttributes.PATTERN_UNITS);
    }

    /** What the coordinates and size of the tile refer to. The element's box if not set. */
    public SvgPattern patternUnits(Units value) {
        return set(SvgAttributes.PATTERN_UNITS, value);
    }

    /** What the coordinates of the content refer to. User space if not set. Null if not set. */
    public Units patternContentUnits() {
        return get(SvgAttributes.PATTERN_CONTENT_UNITS);
    }

    /** What the coordinates of the content refer to. User space if not set. */
    public SvgPattern patternContentUnits(Units value) {
        return set(SvgAttributes.PATTERN_CONTENT_UNITS, value);
    }

    /** Maps the pattern's coordinates, to turn it for instance. Null if not set. */
    public SvgTransform patternTransform() {
        return get(SvgAttributes.PATTERN_TRANSFORM);
    }

    /** Maps the pattern's coordinates, to turn it for instance. */
    public SvgPattern patternTransform(SvgTransform value) {
        return set(SvgAttributes.PATTERN_TRANSFORM, value);
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    public SvgPattern patternTransform(Consumer<SvgTransform> consumer) {
        SvgTransform value = patternTransform();
        if (value == null) {
            value = new SvgTransform();
        }
        consumer.accept(value);
        return patternTransform(value);
    }

    /** Whether content is shown beyond the edges. It is not if not set. Null if not set. */
    public Overflow overflow() {
        return get(SvgAttributes.OVERFLOW);
    }

    /** Whether content is shown beyond the edges. It is not if not set. */
    public SvgPattern overflow(Overflow value) {
        return set(SvgAttributes.OVERFLOW, value);
    }
}
