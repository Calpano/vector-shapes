package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.Keywords.FilterInput;

import java.util.function.Consumer;

/** Puts images onto each other, the first at the bottom, one per {@code feMergeNode}. */
public final class SvgFeMerge extends SvgElement<SvgFeMerge>
        implements IFilterPrimitive<SvgFeMerge> {

    public SvgFeMerge() {
        super("feMerge");
    }

    @Override
    SvgFeMerge create() {
        return new SvgFeMerge();
    }

    /** Appends {@code feMergeNode} and returns it. */
    public SvgFeMergeNode addFeMergeNode() {
        return add(new SvgFeMergeNode());
    }

    /** Appends {@code feMergeNode}, hands it to the consumer, and returns it. */
    public SvgFeMergeNode addFeMergeNode(Consumer<SvgFeMergeNode> consumer) {
        return add(new SvgFeMergeNode(), consumer);
    }

    /** Appends an image: the {@code result} of an earlier step. Returns the new node. */
    public SvgFeMergeNode addFeMergeNode(String in) {
        return addFeMergeNode().in(in);
    }

    /** Appends an image that the filter starts with. Returns the new node. */
    public SvgFeMergeNode addFeMergeNode(FilterInput in) {
        return addFeMergeNode().in(in);
    }
}
