package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ITextContent;
import com.calpano.vectorshapes.trait.ITransformable;
import com.calpano.vectorshapes.value.Keywords.Editable;

import java.util.ArrayList;
import java.util.List;

/** Lines of text at a position, without wrapping. */
public final class SvgText extends SvgElement<SvgText>
        implements IConditional<SvgText>, IFocusable<SvgText>, ITransformable<SvgText>, IProperties<SvgText>, IEffects<SvgText>, ITextContent<SvgText>, IDescribed<SvgText>, IScripted<SvgText>, IAnimatable<SvgText> {

    public SvgText() {
        super("text");
    }

    @Override
    SvgText create() {
        return new SvgText();
    }

    /** Where the characters start, one number for each. Null if not set. */
    public List<Double> x() {
        return get(SvgAttributes.X_LIST);
    }

    /** Where the characters start, one number for each. */
    public SvgText x(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return set(SvgAttributes.X_LIST, list);
    }

    /** The baselines of the characters, one number for each. Null if not set. */
    public List<Double> y() {
        return get(SvgAttributes.Y_LIST);
    }

    /** The baselines of the characters, one number for each. */
    public SvgText y(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return set(SvgAttributes.Y_LIST, list);
    }

    /** The rotation of the characters in degrees; the last number counts for the rest. Null if not set. */
    public List<Double> rotate() {
        return get(SvgAttributes.ROTATE);
    }

    /** The rotation of the characters in degrees; the last number counts for the rest. */
    public SvgText rotate(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return set(SvgAttributes.ROTATE, list);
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
