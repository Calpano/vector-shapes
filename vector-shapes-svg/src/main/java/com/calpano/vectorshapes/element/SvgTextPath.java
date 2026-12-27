package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDocumented;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.ITextContent;
import com.calpano.vectorshapes.trait.ITextFit;
import com.calpano.vectorshapes.value.SvgLength;

/**
 * A part of a {@code text} whose baseline is a {@code path}, by reference. The path's own transform counts, those of the
 * elements around it do not. Characters beyond the ends of the path are not painted. Not in SVG Tiny.
 */
public final class SvgTextPath extends SvgElement<SvgTextPath>
        implements IConditional<SvgTextPath>, IProperties<SvgTextPath>, IEffects<SvgTextPath>, ILinking<SvgTextPath>, IExternal<SvgTextPath>, ITextContent<SvgTextPath>, ITextFit<SvgTextPath>, IDocumented<SvgTextPath>, IAttributeAnimatable<SvgTextPath> {

    public SvgTextPath() {
        super("textPath");
    }

    @Override
    SvgTextPath create() {
        return new SvgTextPath();
    }

    /**
     * Where on the path the text starts, or its middle or end, as {@code text-anchor} says; in user units along the path.
     * Null if not set, or relative: then {@code length(SvgAttributes.START_OFFSET)} has it.
     */
    public Double startOffset() {
        return get(SvgAttributes.START_OFFSET);
    }

    /** Where on the path the text starts, or its middle or end, as {@code text-anchor} says; in user units along the path. */
    public SvgTextPath startOffset(double value) {
        return set(SvgAttributes.START_OFFSET, value);
    }

    /** Where on the path the text starts, or its middle or end; percentages are of the length of the path. */
    public SvgTextPath startOffset(SvgLength value) {
        return length(SvgAttributes.START_OFFSET, value);
    }
}
