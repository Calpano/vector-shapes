package com.calpano.vectorshapes.api;

import java.util.Arrays;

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
 * This goes around the position, and into each triangle of the cavity from the one before. All its points are at its
 * border, and are met one after the other.
 * <p>
 * Coordinates are relative to the position, and in units of the extent of all points.
 */
final class NaturalNeighbors {

    private final Triangulation triangulation;
    private final double qx;
    private final double qy;
    /** The points met so far. */
    private int[] points = new int[12];
    /** Twice the area that each of them loses. */
    private double[] lost = new double[12];
    private int count;
    /** The center of the new triangle at the last side of the cavity, and at the first. */
    private double lastX;
    private double lastY;
    private double firstX;
    private double firstY;

    /** For a position in the triangle, but not at its corners or the border. */
    NaturalNeighbors(Triangulation triangulation, int triangle, double qx, double qy) {
        this.triangulation = triangulation;
        this.qx = qx;
        this.qy = qy;
        int t = 3 * triangle;
        double centerX = centerX(t);
        double centerY = centerY(t);
        meet(triangulation.triangles[t]);
        side(t, centerX, centerY);
        side(t + 1, centerX, centerY);
        side(t + 2, centerX, centerY);
        // the first point was met again at the end
        count--;
        lost[0] += lost[count] + cross(lastX, lastY, firstX, firstY);
        toWeights();
    }

    /** The natural neighbors, in order around the position. */
    int[] points() {
        return Arrays.copyOf(points, count);
    }

    double[] weights() {
        return Arrays.copyOf(lost, count);
    }

    private void toWeights() {
        double sum = 0;
        int kept = 0;
        for (int i = 0; i < count; i++) {
            if (lost[i] > 0) {
                points[kept] = points[i];
                lost[kept++] = lost[i];
                sum += lost[i];
            }
        }
        count = kept;
        for (int i = 0; i < count; i++) {
            lost[i] /= sum;
        }
    }

    private void meet(int point) {
        if (count == points.length) {
            points = Arrays.copyOf(points, 2 * count);
            lost = Arrays.copyOf(lost, 2 * count);
        }
        points[count] = point;
        lost[count++] = 0;
    }

    /**
     * Goes along a side of a triangle of the cavity, or around what is behind it, if that belongs to the cavity too. Its
     * start is the point met last; its end is that afterwards. Adds what the side contributes to the lost areas of both, as
     * in the formula for polygons.
     */
    private void side(int side, double centerX, double centerY) {
        int start = count - 1;
        int other = triangulation.halfedges[side];
        double nextX;
        double nextY;
        if (other != -1 && belongs(other)) {
            int t = other - other % 3;
            nextX = centerX(t);
            nextY = centerY(t);
            int second = TriangulationBuilder.next(other);
            side(second, nextX, nextY);
            side(TriangulationBuilder.next(second), nextX, nextY);
        } else {
            int a = triangulation.triangles[side];
            int b = triangulation.triangles[TriangulationBuilder.next(side)];
            double turn = 2 * cross(x(a), y(a), x(b), y(b));
            nextX = (y(b) * square(a) - y(a) * square(b)) / turn;
            nextY = (x(a) * square(b) - x(b) * square(a)) / turn;
            if (start == 0) {
                firstX = nextX;
                firstY = nextY;
            } else {
                // between the centers of the two new triangles
                lost[start] += cross(lastX, lastY, nextX, nextY);
            }
            lastX = nextX;
            lastY = nextY;
            meet(b);
        }
        double part = cross(centerX, centerY, nextX, nextY);
        lost[start] -= part;
        lost[count - 1] += part;
    }

    /**
     * If the position is in the circle of the triangle behind this side. The two other sides must be visible from the
     * position; that follows from the first, except for rounding errors.
     */
    private boolean belongs(int side) {
        int a = triangulation.triangles[side];
        int b = triangulation.triangles[TriangulationBuilder.next(side)];
        int tip = triangulation.triangles[TriangulationBuilder.next(TriangulationBuilder.next(side))];
        double turnB = cross(x(b), y(b), x(tip), y(tip));
        double turnA = cross(x(tip), y(tip), x(a), y(a));
        return turnA > 0 && turnB > 0
                && square(a) * turnB + square(b) * turnA + square(tip) * cross(x(a), y(a), x(b), y(b)) > 0;
    }

    private double centerX(int t) {
        int c = triangulation.triangles[t + 2];
        double ax = x(triangulation.triangles[t]) - x(c);
        double ay = y(triangulation.triangles[t]) - y(c);
        double bx = x(triangulation.triangles[t + 1]) - x(c);
        double by = y(triangulation.triangles[t + 1]) - y(c);
        return x(c) + (by * (ax * ax + ay * ay) - ay * (bx * bx + by * by)) / (2 * cross(ax, ay, bx, by));
    }

    private double centerY(int t) {
        int c = triangulation.triangles[t + 2];
        double ax = x(triangulation.triangles[t]) - x(c);
        double ay = y(triangulation.triangles[t]) - y(c);
        double bx = x(triangulation.triangles[t + 1]) - x(c);
        double by = y(triangulation.triangles[t + 1]) - y(c);
        return y(c) + (ax * (bx * bx + by * by) - bx * (ax * ax + ay * ay)) / (2 * cross(ax, ay, bx, by));
    }

    private double x(int point) {
        return (triangulation.points[2 * point] - qx) / triangulation.extent;
    }

    private double y(int point) {
        return (triangulation.points[2 * point + 1] - qy) / triangulation.extent;
    }

    private double square(int point) {
        return x(point) * x(point) + y(point) * y(point);
    }

    private static double cross(double ax, double ay, double bx, double by) {
        return ax * by - ay * bx;
    }
}
