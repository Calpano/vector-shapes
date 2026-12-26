package com.calpano.vectorshapes.api;

/**
 * One query for natural neighbors: the weights of Sibson, "A brief description of natural neighbour interpolation", 1981.
 * <p>
 * Each point has a cell, the area that is nearer to it than to all other points. If the position were a point too, it
 * would take its cell from those of the points around it. The weight of a point is its part of that area.
 * <p>
 * The corners of cells are the centers of the circles around triangles. The position changes only the triangles that have
 * it in their circle; together they are the <i>cavity</i>. A point at the cavity loses the area between the centers of its
 * old triangles there, and those of its two new triangles, which have the position as third corner. For a position inside
 * the border all these triangles have an area, so that no cell without an end takes part.
 * <p>
 * Coordinates are relative to the position, and in units of the extent of all points.
 */
final class NaturalNeighbors {

    private final double[] x;
    private final double[] y;
    private final int[] triangles;
    private final int[] halfedges;
    private final boolean[] inCavity;
    /** Twice the area that each point loses. */
    private final double[] lost;
    /** For the points at the cavity, the center of the new triangle at the side that ends there, and that starts there. */
    private final double[] endX;
    private final double[] endY;
    private final double[] startX;
    private final double[] startY;

    /** The weights of all points, most of them 0, for a position in the triangle, but not at its corners or the border. */
    static double[] weights(Triangulation triangulation, int triangle, double x, double y) {
        return new NaturalNeighbors(triangulation, x, y).weights(triangle);
    }

    private NaturalNeighbors(Triangulation triangulation, double qx, double qy) {
        int count = triangulation.points.length / 2;
        x = new double[count];
        y = new double[count];
        for (int i = 0; i < count; i++) {
            x[i] = (triangulation.points[2 * i] - qx) / triangulation.extent;
            y[i] = (triangulation.points[2 * i + 1] - qy) / triangulation.extent;
        }
        triangles = triangulation.triangles;
        halfedges = triangulation.halfedges;
        inCavity = new boolean[triangles.length / 3];
        lost = new double[count];
        endX = new double[count];
        endY = new double[count];
        startX = new double[count];
        startY = new double[count];
    }

    private double[] weights(int triangle) {
        grow(triangle);
        for (int t = 0; t < inCavity.length; t++) {
            if (inCavity[t]) {
                collect(3 * t);
            }
        }
        double sum = 0;
        for (int i = 0; i < lost.length; i++) {
            // the last side of each area, between the centers of the two new triangles
            lost[i] = Math.max(0, lost[i] + cross(endX[i], endY[i], startX[i], startY[i]));
            sum += lost[i];
        }
        for (int i = 0; i < lost.length; i++) {
            lost[i] /= sum;
        }
        return lost;
    }

    /** Finds the cavity, from neighbor to neighbor. */
    private void grow(int triangle) {
        inCavity[triangle] = true;
        for (int side = 3 * triangle; side < 3 * triangle + 3; side++) {
            int other = halfedges[side];
            if (other != -1 && !inCavity[other / 3] && belongs(other)) {
                grow(other / 3);
            }
        }
    }

    /**
     * If the position is in the circle of the triangle behind this side. The two other sides must be visible from the
     * position; that follows from the first, except for rounding errors.
     */
    private boolean belongs(int side) {
        int a = triangles[side];
        int b = triangles[TriangulationBuilder.next(side)];
        int tip = triangles[TriangulationBuilder.next(TriangulationBuilder.next(side))];
        double turnB = cross(x[b], y[b], x[tip], y[tip]);
        double turnA = cross(x[tip], y[tip], x[a], y[a]);
        return turnA > 0 && turnB > 0
                && square(a) * turnB + square(b) * turnA + square(tip) * cross(x[a], y[a], x[b], y[b]) > 0;
    }

    /** Adds what the sides of a triangle of the cavity contribute to the areas, as in the formula for polygons. */
    private void collect(int t) {
        int c = triangles[t + 2];
        double centerX = centerX(triangles[t], triangles[t + 1], c);
        double centerY = centerY(triangles[t], triangles[t + 1], c);
        for (int side = t; side < t + 3; side++) {
            int a = triangles[side];
            int b = triangles[TriangulationBuilder.next(side)];
            int other = halfedges[side];
            if (other != -1 && inCavity[other / 3]) {
                // around b, the center behind this side comes next. The same side of the neighbor does it for a
                int o = other - other % 3;
                lost[b] += cross(centerX, centerY, centerX(triangles[o], triangles[o + 1], triangles[o + 2]),
                        centerY(triangles[o], triangles[o + 1], triangles[o + 2]));
            } else {
                double turn = 2 * cross(x[a], y[a], x[b], y[b]);
                double newX = (y[b] * square(a) - y[a] * square(b)) / turn;
                double newY = (x[a] * square(b) - x[b] * square(a)) / turn;
                lost[b] += cross(centerX, centerY, newX, newY);
                lost[a] += cross(newX, newY, centerX, centerY);
                endX[b] = newX;
                endY[b] = newY;
                startX[a] = newX;
                startY[a] = newY;
            }
        }
    }

    private double centerX(int a, int b, int c) {
        double ax = x[a] - x[c];
        double ay = y[a] - y[c];
        double bx = x[b] - x[c];
        double by = y[b] - y[c];
        return x[c] + (by * (ax * ax + ay * ay) - ay * (bx * bx + by * by)) / (2 * cross(ax, ay, bx, by));
    }

    private double centerY(int a, int b, int c) {
        double ax = x[a] - x[c];
        double ay = y[a] - y[c];
        double bx = x[b] - x[c];
        double by = y[b] - y[c];
        return y[c] + (ax * (bx * bx + by * by) - bx * (ax * ax + ay * ay)) / (2 * cross(ax, ay, bx, by));
    }

    private double square(int i) {
        return x[i] * x[i] + y[i] * y[i];
    }

    private static double cross(double ax, double ay, double bx, double by) {
        return ax * by - ay * bx;
    }
}
