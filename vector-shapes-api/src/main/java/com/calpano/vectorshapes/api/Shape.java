package com.calpano.vectorshapes.api;

import java.util.List;

/**
 * A small picture, such as an icon: filled areas, drawn one over the other, in a space from (0, 0) to
 * ({@code width}, {@code height}) in units of its own.
 */
public record Shape(double width, double height, List<Layer> layers) {

    /**
     * An area.
     *
     * @param path    its outline; whoever draws it copies it, as paths are mutable
     * @param color   any name that who draws it understands, such as one of CSS; null for the color of what is around
     * @param opacity 0 to 1
     */
    public record Layer(Path path, String color, double opacity) {

        public Layer(Path path) {
            this(path, null, 1);
        }
    }

    public Shape {
        layers = List.copyOf(layers);
    }

    /** One area in the color of what is around, its outline read by {@link Path#of}. */
    public static Shape of(double width, double height, String path) throws IllegalArgumentException {
        return new Shape(width, height, List.of(new Layer(Path.of(path))));
    }
}
