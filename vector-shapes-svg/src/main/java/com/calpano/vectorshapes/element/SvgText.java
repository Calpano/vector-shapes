package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ITextContent;
import com.calpano.vectorshapes.trait.ITextLayout;
import com.calpano.vectorshapes.trait.ITransformable;
import com.calpano.vectorshapes.value.Keywords.Editable;

/** Lines of text at a position, without wrapping. */
public final class SvgText extends SvgElement<SvgText>
        implements IConditional<SvgText>, IFocusable<SvgText>, ITransformable<SvgText>, IProperties<SvgText>, IEffects<SvgText>, ITextContent<SvgText>, ITextLayout<SvgText>, IDescribed<SvgText>, IScripted<SvgText>, IAnimatable<SvgText> {

    public SvgText() {
        super("text");
    }

    @Override
    SvgText create() {
        return new SvgText();
    }

    /** Whether the user can edit the text. Null if not set. */
    public Editable editable() {
        return get(SvgAttributes.EDITABLE);
    }

    /** Whether the user can edit the text. */
    public SvgText editable(Editable value) {
        return set(SvgAttributes.EDITABLE, value);
    }
}
