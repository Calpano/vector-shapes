package com.calpano.vectorshapes.layers;

import com.calpano.vectorshapes.api.Affine;
import com.calpano.vectorshapes.api.Bounds;

/**
 * For programs that paint themselves: a rectangle from (0, 0), and anything that says what to paint there.
 *
 * @param payload is never looked at; may be null. When mixed, it comes from the base
 */
public record BoxContent(double width, double height, Object payload) implements ILayerContent {

    @Override
    public BoxContent mix(ILayerContent other, double t) {
        if (!(other instanceof BoxContent box) || t == 0 || box.width == width && box.height == height) {
            return this;
        }
        return new BoxContent(width + (box.width - width) * t, height + (box.height - height) * t, payload);
    }

    @Override
    public Bounds bounds(Affine affine) {
        return Bounds.of(0, 0, width, height).transformed(affine);
    }
}
