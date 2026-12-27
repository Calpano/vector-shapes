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

import java.util.function.Consumer;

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

    /** Appends {@code textPath} and returns it. */
    public SvgTextPath addTextPath() {
        return add(new SvgTextPath());
    }

    /** Appends {@code textPath}, hands it to the consumer, and returns it. */
    public SvgTextPath addTextPath(Consumer<SvgTextPath> consumer) {
        return add(new SvgTextPath(), consumer);
    }

    /** Appends a {@code textPath} with this text along a path and returns it. The path must have an id already. */
    public SvgTextPath addTextPath(SvgPath path, String text) {
        return addTextPath().href(path).characters(text);
    }

    /** Appends a {@code textPath} with this text and returns it. The path is given as {@code #id}. */
    public SvgTextPath addTextPath(String href, String text) {
        return addTextPath().href(href).characters(text);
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
