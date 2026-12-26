package com.calpano.vectorshapes.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Builds a {@link Triangulation}: adds the points from left to right, each with triangles to the part of the border that
 * it sees; flips sides until the triangles are Delaunay; settles ties, where both diagonals are fine; and removes triangles at the border that are only there because
 * of rounding errors.
 * <p>
 * It works on a grid of whole numbers, fine enough that rounding to it is far below the tolerance, and coarse
 * enough that {@link #turn} is exact in doubles. So triangles never overlap there, whatever the input.
 * <p>
 * Triangles are three entries in {@code triangles}. An entry e stands for the point, and also for the side from there to
 * the point at {@code next(e)}; {@code halfedges[e]} is that side in the neighbor, or -1 at the border.
 */
final class TriangulationBuilder {

    /** With differences up to 2^26, products have 52 bits, and their difference 53. */
    private static final double GRID = 1 << 26;

    /** Bounds the relative rounding error of {@link #inCircle}, whose differences are exact: 10 * 2^-53, and a bit. */
    private static final double CIRCLE_ERROR = 1.2e-15;

    /** The slope of the direction where {@link #isBefore} starts to count, one that is unlikely for a diagonal. */
    private static final double FIRST_SLOPE = 0.0123456789;

    private final int count;
    private final double[] gridX;
    private final double[] gridY;
    private int[] triangles;
    private int[] halfedges;
    private double extent;
    private int size;
    /** The border while points are added: for each point on it the next, the one before, and the side to the next. */
    private final int[] hullNext;
    private final int[] hullPrevious;
    private final int[] hullSide;
    /** The border at the end: points, and the side from there to the next, or -1 if there is no triangle at it. */
    private final List<Integer> border = new ArrayList<>();
    private final List<Integer> borderSides = new ArrayList<>();

    TriangulationBuilder(double[] points) {
        count = points.length / 2;
        gridX = new double[count];
        gridY = new double[count];
        triangles = new int[6 * count];
        halfedges = new int[6 * count];
        hullNext = new int[count];
        hullPrevious = new int[count];
        hullSide = new int[count];
        toGrid(points);
        List<Integer> order = order();
        int line = lineLength(order);
        if (line == count) {
            thereAndBack(order);
            return;
        }
        fan(order, line);
        for (int i = line + 1; i < count; i++) {
            add(order.get(i), order.get(i - 1));
        }
        flipAll();
        settleTies();
        collectBorder(order.get(0));
        removeThin();
    }

    int[] triangles() {
        return Arrays.copyOf(triangles, size);
    }

    /** The greater of width and height of all points. */
    double extent() {
        return extent;
    }

    int[] halfedges() {
        return Arrays.copyOf(halfedges, size);
    }

    int[] hull() {
        int[] hull = new int[border.size()];
        for (int i = 0; i < hull.length; i++) {
            hull[i] = border.get(i);
        }
        return hull;
    }

    private void toGrid(double[] points) {
        Bounds bounds = Bounds.EMPTY;
        for (int i = 0; i < count; i++) {
            bounds = bounds.with(points[2 * i], points[2 * i + 1]);
        }
        extent = Math.max(bounds.width(), bounds.height());
        if (Double.isInfinite(extent)) {
            throw new IllegalArgumentException("Points are too far apart");
        }
        for (int i = 0; i < count; i++) {
            // on extent 0, all points coincide
            double x = extent == 0 ? 0 : (points[2 * i] - bounds.left()) / extent;
            double y = extent == 0 ? 0 : (points[2 * i + 1] - bounds.top()) / extent;
            gridX[i] = Math.floor(x * GRID + 0.5);
            gridY[i] = Math.floor(y * GRID + 0.5);
        }
        double tolerance = Triangulation.TOLERANCE * GRID;
        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                if (squareDistance(i, j) <= tolerance * tolerance) {
                    throw new CoincidentPointsException(i, j);
                }
            }
        }
    }

    /** All points from left to right, those with the same x from top to bottom. */
    private List<Integer> order() {
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            order.add(i);
        }
        order.sort((a, b) -> gridX[a] != gridX[b] ? Double.compare(gridX[a], gridX[b]) : Double.compare(gridY[a], gridY[b]));
        return order;
    }

    /** How many of the first points are on one line. */
    private int lineLength(List<Integer> order) {
        int line = Math.min(2, count);
        while (line < count && turn(order.get(0), order.get(1), order.get(line)) == 0) {
            line++;
        }
        return line;
    }

    private void thereAndBack(List<Integer> line) {
        border.addAll(line);
        for (int i = count - 2; i > 0; i--) {
            border.add(line.get(i));
        }
    }

    /** The first triangles: from the first points, which are on a line, to the one after them. */
    private void fan(List<Integer> order, int length) {
        int tip = order.get(length);
        List<Integer> line = new ArrayList<>(order.subList(0, length));
        if (turn(line.get(0), line.get(1), tip) < 0) {
            for (int i = 0; i < length; i++) {
                line.set(i, order.get(length - 1 - i));
            }
        }
        int before = -1;
        for (int i = 0; i + 1 < length; i++) {
            int t = addTriangle(line.get(i), line.get(i + 1), tip);
            hullLink(line.get(i), line.get(i + 1), t);
            if (i == 0) {
                hullLink(tip, line.get(0), t + 2);
            } else {
                link(t + 2, before);
            }
            before = t + 1;
        }
        hullLink(line.get(length - 1), tip, before);
    }

    /**
     * Adds a point that is to the right of all others.
     *
     * @param last the one added before: as it was the rightmost, the new one sees a side of the border that starts or
     *             ends there
     */
    private void add(int point, int last) {
        int start = last;
        while (turn(hullPrevious[start], start, point) < 0) {
            start = hullPrevious[start];
        }
        int end = last;
        while (turn(end, hullNext[end], point) < 0) {
            end = hullNext[end];
        }
        int before = -1;
        int a = start;
        while (a != end) {
            int b = hullNext[a];
            int t = addTriangle(b, a, point);
            link(t, hullSide[a]);
            if (a == start) {
                hullSide[a] = t + 1;
            } else {
                link(t + 1, before);
            }
            before = t + 2;
            a = b;
        }
        hullLink(start, point, hullSide[start]);
        hullLink(point, end, before);
    }

    private void hullLink(int from, int to, int side) {
        hullNext[from] = to;
        hullPrevious[to] = from;
        hullSide[from] = side;
    }

    private int addTriangle(int a, int b, int c) {
        int t = size;
        triangles[t] = a;
        triangles[t + 1] = b;
        triangles[t + 2] = c;
        halfedges[t] = -1;
        halfedges[t + 1] = -1;
        halfedges[t + 2] = -1;
        size += 3;
        return t;
    }

    private void link(int a, int b) {
        halfedges[a] = b;
        if (b != -1) {
            halfedges[b] = a;
        }
    }

    static int next(int side) {
        return side % 3 == 2 ? side - 2 : side + 1;
    }

    /** Flips until nothing changes. This ends, as each flip is a sure improvement: see {@link #inCircle}. */
    private void flipAll() {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int side = 0; side < size; side++) {
                changed |= flip(side);
            }
        }
    }

    /** Two triangles with a common side get the other diagonal of their quadrangle instead, if that is better. */
    private boolean flip(int a) {
        int b = halfedges[a];
        if (b == -1 || !inCircle(triangles[a], triangles[next(a)], tip(a), tip(b))) {
            return false;
        }
        swapDiagonal(a, b);
        return true;
    }

    /**
     * With four points on a circle, but for rounding errors, both diagonals are fine. Then the direction decides, so that
     * rounding errors do not. This ends, as each change replaces a side by one of an earlier direction.
     */
    private void settleTies() {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int a = 0; a < size; a++) {
                int b = halfedges[a];
                if (b != -1 && isBefore(tip(a), tip(b), triangles[a], triangles[b]) && isTie(a, b)) {
                    swapDiagonal(a, b);
                    changed = true;
                }
            }
        }
    }

    /** If the direction of the line from a to b, either way, comes before that from c to d. */
    private boolean isBefore(int a, int b, int c, int d) {
        double abx = gridX[b] - gridX[a];
        double aby = gridY[b] - gridY[a];
        double cdx = gridX[d] - gridX[c];
        double cdy = gridY[d] - gridY[c];
        double turn = abx * cdy - aby * cdx;
        // each negative factor stands for turning one of them around
        return turn * (aby - FIRST_SLOPE * abx) * (cdy - FIRST_SLOPE * cdx) > 0;
    }

    /** If the two triangles have the same circle, up to the tolerance, and their quadrangle has corners at all four points. */
    private boolean isTie(int a, int b) {
        int start = triangles[a];
        int end = triangles[b];
        int aTip = tip(a);
        int bTip = tip(b);
        double turn = turn(start, end, aTip);
        double sides = length(start, end) * length(end, aTip) * length(aTip, start);
        // Sides by turn is the diameter. Circles far greater than all points belong to flat triangles, and are no ties.
        // The determinant is turn * (r^2 - e^2), with e from the tip of b to the center: about turn * 2r * its distance to
        // the circle.
        return sides <= 2 * GRID * turn
                && Math.abs(circleDeterminant(start, end, aTip, bTip)) <= Triangulation.TOLERANCE * GRID * sides
                && turn(aTip, bTip, end) > 0 && turn(bTip, aTip, start) > 0;
    }

    private void swapDiagonal(int a, int b) {
        int aTip = next(next(a));
        int bTip = next(next(b));
        triangles[a] = triangles[bTip];
        triangles[b] = triangles[aTip];
        link(a, halfedges[bTip]);
        link(b, halfedges[aTip]);
        link(aTip, bTip);
    }

    /** The point opposite to a side. */
    private int tip(int side) {
        return triangles[next(next(side))];
    }

    private void collectBorder(int start) {
        for (int side = 0; side < size; side++) {
            if (halfedges[side] == -1) {
                hullSide[triangles[side]] = side;
            }
        }
        int point = start;
        do {
            border.add(point);
            borderSides.add(hullSide[point]);
            point = triangles[next(hullSide[point])];
        } while (point != start);
    }

    /**
     * If a point is a rounding error away from the line between two others, the border passes it by. That triangle is
     * removed, which puts the point on the border.
     */
    private void removeThin() {
        int i = 0;
        while (i < border.size()) {
            int side = borderSides.get(i);
            if (side == -1 || !isThin(side)) {
                i++;
                continue;
            }
            int second = next(side);
            int third = next(second);
            // from the end of the side to the tip, and from there to its start; seen from the other side
            borderSides.set(i, detach(third));
            border.add(i + 1, triangles[third]);
            borderSides.add(i + 1, detach(second));
            triangles[side] = -1;
        }
        compact();
    }

    /** The same side in the neighbor, which is now at the border; -1 if this one was there already. */
    private int detach(int side) {
        int other = halfedges[side];
        if (other != -1) {
            halfedges[other] = -1;
            return other;
        }
        int at = borderSides.indexOf(side);
        borderSides.set(at, -1);
        return -1;
    }

    /** If the tip is within the tolerance of this side, between its ends. */
    private boolean isThin(int side) {
        int a = triangles[side];
        int b = triangles[next(side)];
        int tip = tip(side);
        double length = squareDistance(a, b);
        return length >= squareDistance(b, tip) && length >= squareDistance(tip, a)
                && turn(a, b, tip) <= Triangulation.TOLERANCE * GRID * Math.sqrt(length);
    }

    /** Closes the gaps of removed triangles, whose first entry is -1. */
    private void compact() {
        int[] moved = new int[size];
        int kept = 0;
        for (int t = 0; t < size; t += 3) {
            for (int i = t; i < t + 3; i++) {
                moved[i] = kept + i - t;
            }
            if (triangles[t] != -1 && triangles[t + 1] != -1 && triangles[t + 2] != -1) {
                kept += 3;
            }
        }
        int[] newTriangles = new int[kept];
        int[] newHalfedges = new int[kept];
        for (int t = 0; t < size; t += 3) {
            if (triangles[t] != -1 && triangles[t + 1] != -1 && triangles[t + 2] != -1) {
                for (int i = t; i < t + 3; i++) {
                    newTriangles[moved[i]] = triangles[i];
                    newHalfedges[moved[i]] = halfedges[i] == -1 ? -1 : moved[halfedges[i]];
                }
            }
        }
        triangles = newTriangles;
        halfedges = newHalfedges;
        size = kept;
    }

    private double length(int a, int b) {
        return Math.sqrt(squareDistance(a, b));
    }

    private double squareDistance(int a, int b) {
        double dx = gridX[a] - gridX[b];
        double dy = gridY[a] - gridY[b];
        return dx * dx + dy * dy;
    }

    /** Twice the area of the triangle; 0 if on a line, negative if it turns the other way than all triangles here. Exact. */
    private double turn(int a, int b, int c) {
        return (gridX[b] - gridX[a]) * (gridY[c] - gridY[a]) - (gridY[b] - gridY[a]) * (gridX[c] - gridX[a]);
    }

    /** If d is surely inside the circle through the triangle's corners, that is by more than the rounding error. */
    private boolean inCircle(int a, int b, int c, int d) {
        double terms = squareDistance(a, d) * crossTerms(b, c, d) + squareDistance(b, d) * crossTerms(c, a, d)
                + squareDistance(c, d) * crossTerms(a, b, d);
        return circleDeterminant(a, b, c, d) > CIRCLE_ERROR * terms;
    }

    /** Positive if d is inside the circle through the triangle's corners. */
    private double circleDeterminant(int a, int b, int c, int d) {
        return squareDistance(a, d) * turn(d, b, c) + squareDistance(b, d) * turn(d, c, a) + squareDistance(c, d) * turn(d, a, b);
    }

    /** The products in {@code turn(d, a, b)}, without their signs. */
    private double crossTerms(int a, int b, int d) {
        return Math.abs((gridX[a] - gridX[d]) * (gridY[b] - gridY[d])) + Math.abs((gridY[a] - gridY[d]) * (gridX[b] - gridX[d]));
    }
}
