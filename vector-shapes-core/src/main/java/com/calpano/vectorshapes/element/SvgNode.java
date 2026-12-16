package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.write.SvgWriter;

/** Anything in the tree: an {@link SvgElement}, {@link SvgCharacters} or {@link SvgRawXml}. */
public abstract class SvgNode {

    private SvgElement<?> parent;

    SvgNode() {
    }

    /** The element this is in, or null. */
    public SvgElement<?> parent() {
        return parent;
    }

    void parent(SvgElement<?> newParent) {
        parent = newParent;
    }

    /** Takes this node, with all it contains, out of its parent. Without a parent, does nothing. */
    public void detach() {
        if (parent != null) {
            parent.forget(this);
            parent = null;
        }
    }

    /**
     * Puts another node in this one's place.
     *
     * @throws IllegalStateException    if this node has no parent
     * @throws IllegalArgumentException if the replacement contains this node
     */
    public void replaceWith(SvgNode replacement) throws IllegalStateException, IllegalArgumentException {
        if (parent == null) {
            throw new IllegalStateException("a node without a parent cannot be replaced");
        }
        if (replacement == this) {
            return;
        }
        SvgElement<?> place = parent;
        place.insertBefore(this, replacement);
        detach();
    }

    /** A deep copy without a parent. Ids are copied too, so change them before adding it to the same drawing. */
    public abstract SvgNode copy();

    /** This node as SVG, as {@link SvgWriter#DEFAULT} writes it. */
    public String toSvg() {
        return SvgWriter.DEFAULT.write(this);
    }

    @Override
    public String toString() {
        return toSvg();
    }
}
