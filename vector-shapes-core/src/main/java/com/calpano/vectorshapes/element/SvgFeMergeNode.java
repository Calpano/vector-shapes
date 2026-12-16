package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput;

/** One of the images that {@code feMerge} puts onto each other. */
public final class SvgFeMergeNode extends SvgElement<SvgFeMergeNode>
        implements IFilterInput<SvgFeMergeNode>, IAttributeAnimatable<SvgFeMergeNode> {

    public SvgFeMergeNode() {
        super("feMergeNode");
    }

    @Override
    SvgFeMergeNode create() {
        return new SvgFeMergeNode();
    }
}
