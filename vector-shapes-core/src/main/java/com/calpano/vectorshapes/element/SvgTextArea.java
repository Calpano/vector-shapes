package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IPositioned;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ITextAreaContent;
import com.calpano.vectorshapes.trait.ITransformable;
import com.calpano.vectorshapes.value.Keywords.Editable;
import com.calpano.vectorshapes.value.SvgLength;

/** Text that is wrapped to fit an area. */
public final class SvgTextArea extends SvgElement<SvgTextArea>
        implements IConditional<SvgTextArea>, IFocusable<SvgTextArea>, ITransformable<SvgTextArea>, IProperties<SvgTextArea>, IEffects<SvgTextArea>, IPositioned<SvgTextArea>, ITextAreaContent<SvgTextArea>, IDescribed<SvgTextArea>, IScripted<SvgTextArea>, IAnimatable<SvgTextArea> {

    public SvgTextArea() {
        super("textArea");
    }

    @Override
    SvgTextArea create() {
        return new SvgTextArea();
    }

    /** The width to wrap at; as wide as needed if not set. Null if not set. */
    public Double width() {
        return get(SvgAttributes.WIDTH);
    }

    /** The width to wrap at; as wide as needed if not set. */
    public SvgTextArea width(double value) {
        return set(SvgAttributes.WIDTH, value);
    }

    /** The width to wrap at; as wide as needed if not set. */
    public SvgTextArea width(SvgLength value) {
        return length(SvgAttributes.WIDTH, value);
    }

    /** The height after which text is not shown; unlimited if not set. Null if not set. */
    public Double height() {
        return get(SvgAttributes.HEIGHT);
    }

    /** The height after which text is not shown; unlimited if not set. */
    public SvgTextArea height(double value) {
        return set(SvgAttributes.HEIGHT, value);
    }

    /** The height after which text is not shown; unlimited if not set. */
    public SvgTextArea height(SvgLength value) {
        return length(SvgAttributes.HEIGHT, value);
    }

    /** Whether the user can edit the text. Null if not set. */
    public Editable editable() {
        return get(SvgAttributes.EDITABLE);
    }

    /** Whether the user can edit the text. */
    public SvgTextArea editable(Editable value) {
        return set(SvgAttributes.EDITABLE, value);
    }
}
