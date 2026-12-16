package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IContainsShapes;
import com.calpano.vectorshapes.trait.IDocumented;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.ITransformable;
import com.calpano.vectorshapes.value.Keywords.Units;

/** Shapes that cut out the elements that refer to it by {@code clipPath}. Only their outlines count, not their paint. */
public final class SvgClipPath extends SvgElement<SvgClipPath>
        implements IExternal<SvgClipPath>, IConditional<SvgClipPath>, ITransformable<SvgClipPath>, IProperties<SvgClipPath>, IEffects<SvgClipPath>, IContainsShapes<SvgClipPath>, IDocumented<SvgClipPath>, IAnimatable<SvgClipPath> {

    public SvgClipPath() {
        super("clipPath");
    }

    @Override
    SvgClipPath create() {
        return new SvgClipPath();
    }

    /** What the coordinates of the content refer to. User space if not set. Null if not set. */
    public Units clipPathUnits() {
        return get(SvgAttributes.CLIP_PATH_UNITS);
    }

    /** What the coordinates of the content refer to. User space if not set. */
    public SvgClipPath clipPathUnits(Units value) {
        return set(SvgAttributes.CLIP_PATH_UNITS, value);
    }
}
