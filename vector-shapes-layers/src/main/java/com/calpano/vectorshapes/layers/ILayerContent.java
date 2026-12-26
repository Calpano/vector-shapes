package com.calpano.vectorshapes.layers;

import com.calpano.vectorshapes.api.Affine;
import com.calpano.vectorshapes.api.Bounds;

/** What there is to see in a {@link Layer}, in coordinates of its own. Must be immutable, as many views share it. */
public interface ILayerContent {

    /**
     * Something between this and another content. What cannot be mixed, such as text, comes from this one, the base; so if
     * the other is of another kind, this is the result.
     *
     * @param t how much of the other there is, from 0 to 1
     * @return this same instance if nothing changes, so that others can see that
     */
    ILayerContent mix(ILayerContent other, double t);

    /** The box around it after the matrix; {@link Bounds#EMPTY} if there is nothing to see, or it is not known. */
    Bounds bounds(Affine affine);
}
