package com.calpano.vectorshapes.spec;

/** What a drawing may use. */
public enum SvgProfile {

    /** SVG Tiny 1.2, as specified. */
    TINY,

    /**
     * SVG Tiny 1.2, and from SVG 1.1 and SVG 2: arcs in paths, {@code opacity} on all painted elements, colors with
     * alpha, gradients with focus, transform, spread method and references to other gradients, and the elements
     * {@code textPath}, {@code clipPath}, {@code mask}, {@code pattern}, {@code marker} and {@code filter}. Browsers render it.
     */
    EXTENDED
}
