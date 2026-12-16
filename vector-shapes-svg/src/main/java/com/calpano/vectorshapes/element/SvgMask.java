package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IRegion;
import com.calpano.vectorshapes.value.Keywords.Units;

/** Content whose brightness is the opacity of the elements that refer to it by {@code mask}: white shows, black hides. Its region reaches 10% beyond the element if not set. */
public final class SvgMask extends SvgElement<SvgMask>
        implements IExternal<SvgMask>, IConditional<SvgMask>, IProperties<SvgMask>, IMarked<SvgMask>, IRegion<SvgMask>, IContainer<SvgMask> {

    public SvgMask() {
        super("mask");
    }

    @Override
    SvgMask create() {
        return new SvgMask();
    }

    /** What the coordinates of the region refer to. The element's box if not set. Null if not set. */
    public Units maskUnits() {
        return get(SvgAttributes.MASK_UNITS);
    }

    /** What the coordinates of the region refer to. The element's box if not set. */
    public SvgMask maskUnits(Units value) {
        return set(SvgAttributes.MASK_UNITS, value);
    }

    /** What the coordinates of the content refer to. User space if not set. Null if not set. */
    public Units maskContentUnits() {
        return get(SvgAttributes.MASK_CONTENT_UNITS);
    }

    /** What the coordinates of the content refer to. User space if not set. */
    public SvgMask maskContentUnits(Units value) {
        return set(SvgAttributes.MASK_CONTENT_UNITS, value);
    }
}
