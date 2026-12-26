package com.calpano.vectorshapes.api;

/** Two points of a {@link Triangulation} are the same, or too close to tell apart. */
public final class CoincidentPointsException extends IllegalArgumentException {

    private final int first;
    private final int second;

    CoincidentPointsException(int first, int second) {
        super("Points " + first + " and " + second + " coincide");
        this.first = first;
        this.second = second;
    }

    /** The lower index of the two. */
    public int first() {
        return first;
    }

    /** The higher index of the two. */
    public int second() {
        return second;
    }
}
