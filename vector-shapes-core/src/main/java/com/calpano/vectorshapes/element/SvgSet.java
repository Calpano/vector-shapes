package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatesAttribute;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ITimed;

/** Sets an attribute or property for some time. */
public final class SvgSet extends SvgElement<SvgSet>
        implements ITimed<SvgSet>, IConditional<SvgSet>, ILinking<SvgSet>, IAnimatesAttribute<SvgSet>, IDescribed<SvgSet>, IScripted<SvgSet> {

    public SvgSet() {
        super("set");
    }

    @Override
    SvgSet create() {
        return new SvgSet();
    }

    /** The value to set. Null if not set. */
    public String to() {
        return get(SvgAttributes.TO);
    }

    /** The value to set. */
    public SvgSet to(String value) {
        return set(SvgAttributes.TO, value);
    }
}
