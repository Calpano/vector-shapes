package com.calpano.vectorshapes.layers;

/**
 * How a layer comes into being, and vanishes: out of another one, instead of being faded where it is.
 *
 * @param from    the id of the other one
 * @param isWhole if so, it starts right there in its full size, as a copy would; else it grows from nothing
 */
public record Emerge(String from, boolean isWhole) {
}
