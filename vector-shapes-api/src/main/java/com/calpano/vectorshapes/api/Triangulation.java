package com.calpano.vectorshapes.api;

/**
 * Triangles between points, as even as possible (Delaunay): no point is inside the circle through the corners of a
 * triangle. {@link #project} says which points are around a position, and how much each of them counts there.
 * <p>
 * Points are named by their index in the input. One point, two points, or all points on a line are fine; then there are
 * no triangles. Distances up to a millionth of the extent of all points count as rounding errors: a point that is so
 * little inside of a straight border is on the border, and one that is so little inside of a circle is on the circle.
 * <p>
 * With four or more points on a circle, several triangulations are equally good. The choice does not depend on the order
 * of the points.
 * <p>
 * Made for some dozens of points: queries look at all triangles.
 */
public final class Triangulation {

    /** What counts as a rounding error, as a part of the greater of width and height of all points. */
    static final double TOLERANCE = 1e-6;

    /** By how much a weight may be negative from rounding. For the thinnest triangles, that is up to about 1e-10. */
    private static final double WEIGHT_ERROR = 1e-9;

    private final double[] points;
    /** Three points for each triangle, see {@link TriangulationBuilder}. */
    final int[] triangles;
    /** For each side of a triangle the same side of its neighbor, or -1. */
    final int[] halfedges;
    /** The points along the border, closed. Where there is no area, it goes there and back: 0, 1, 2, 1. */
    final int[] hull;

    private Triangulation(double[] points, TriangulationBuilder builder) {
        this.points = points;
        this.triangles = builder.triangles();
        this.halfedges = builder.halfedges();
        this.hull = builder.hull();
    }

    /**
     * Triangulates points.
     *
     * @param points x and y of each point, in turns; at least one point
     * @throws CoincidentPointsException if two points are the same, or closer than the tolerance
     * @throws IllegalArgumentException  if there is no point, a y is missing, or a number is not finite
     */
    public static Triangulation of(double... points) throws IllegalArgumentException {
        if (points.length == 0) {
            throw new IllegalArgumentException("No points");
        }
        if (points.length % 2 != 0) {
            throw new IllegalArgumentException("The last point has no y");
        }
        double[] copy = new double[points.length];
        for (int i = 0; i < points.length; i++) {
            copy[i] = finite(points[i]);
        }
        return new Triangulation(copy, new TriangulationBuilder(copy));
    }

    private static double finite(double number) {
        if (Double.isNaN(number) || Double.isInfinite(number)) {
            throw new IllegalArgumentException("Not a finite number: " + number);
        }
        return number;
    }

    /** The number of triangles; 0 if all points are on a line. */
    public int triangleCount() {
        return triangles.length / 3;
    }

    /**
     * A corner of a triangle, as the index of a point.
     *
     * @param triangle from 0 to below {@link #triangleCount}
     * @param corner   0, 1 or 2
     */
    public int trianglePoint(int triangle, int corner) {
        checkIndex(triangle, triangleCount());
        checkIndex(corner, 3);
        return triangles[3 * triangle + corner];
    }

    /** The triangle that holds the position, or -1 if none does. On a common side, it is one of the two. */
    public int triangleAt(double x, double y) {
        int best = -1;
        double bestWeight = -WEIGHT_ERROR;
        for (int t = 0; t < triangles.length; t += 3) {
            double w0 = weight(t, 0, x, y);
            double w1 = weight(t, 1, x, y);
            double least = Math.min(Math.min(w0, w1), 1 - w0 - w1);
            // the best of all, not the first without a negative weight: rounding may leave none on a common side
            if (least >= bestWeight) {
                best = t / 3;
                bestWeight = least;
            }
        }
        return best;
    }

    /** The barycentric weight of a corner, 1 there and 0 on the side opposite to it. NaN without an area. */
    private double weight(int t, int corner, double x, double y) {
        int p = 2 * triangles[t + corner];
        int a = 2 * triangles[t + (corner + 1) % 3];
        int b = 2 * triangles[t + (corner + 2) % 3];
        double abx = points[b] - points[a];
        double aby = points[b + 1] - points[a + 1];
        return (abx * (y - points[a + 1]) - aby * (x - points[a]))
                / (abx * (points[p + 1] - points[a + 1]) - aby * (points[p] - points[a]));
    }

    /**
     * The position itself if it is in a triangle, else the nearest one on the border.
     *
     * @throws IllegalArgumentException if a number is not finite
     */
    public Projection project(double x, double y) throws IllegalArgumentException {
        finite(x);
        finite(y);
        int triangle = triangleAt(x, y);
        if (triangle >= 0) {
            int t = 3 * triangle;
            double w0 = Math.max(0, weight(t, 0, x, y));
            double w1 = Math.max(0, weight(t, 1, x, y));
            double w2 = Math.max(0, 1 - w0 - w1);
            double sum = w0 + w1 + w2;
            return new Projection(x, y, 0, 3, triangles[t], triangles[t + 1], triangles[t + 2],
                    w0 / sum, w1 / sum, w2 / sum);
        }
        return onBorder(x, y);
    }

    private Projection onBorder(double x, double y) {
        int bestA = hull[0];
        int bestB = hull[0];
        double bestT = 0;
        double bestX = points[2 * bestA];
        double bestY = points[2 * bestA + 1];
        double best = square(x - bestX) + square(y - bestY);
        for (int i = 0; i < hull.length; i++) {
            int a = hull[i];
            int b = hull[(i + 1) % hull.length];
            double ax = points[2 * a];
            double ay = points[2 * a + 1];
            double abx = points[2 * b] - ax;
            double aby = points[2 * b + 1] - ay;
            double t = a == b ? 0 : ((x - ax) * abx + (y - ay) * aby) / (abx * abx + aby * aby);
            t = Math.max(0, Math.min(1, t));
            // the end itself, as ax + abx may be next to it
            double px = t == 1 ? points[2 * b] : ax + t * abx;
            double py = t == 1 ? points[2 * b + 1] : ay + t * aby;
            double distance = square(x - px) + square(y - py);
            if (distance < best) {
                best = distance;
                bestA = a;
                bestB = b;
                bestT = t;
                bestX = px;
                bestY = py;
            }
        }
        double distance = Math.sqrt(best);
        if (bestT == 0 || bestT == 1) {
            return new Projection(bestX, bestY, distance, 1, bestT == 0 ? bestA : bestB, -1, -1, 1, 0, 0);
        }
        return new Projection(bestX, bestY, distance, 2, bestA, bestB, -1, 1 - bestT, bestT, 0);
    }

    private static double square(double d) {
        return d * d;
    }

    private static void checkIndex(int index, int size) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(index + " is not from 0 to below " + size);
        }
    }

    /**
     * A position in the area of the points, as a mix of one to three of them: a single point, two for a position on the
     * border between them, or three for one in a triangle.
     */
    public static final class Projection {

        private final double x;
        private final double y;
        private final double distance;
        private final int count;
        private final int point0;
        private final int point1;
        private final int point2;
        private final double weight0;
        private final double weight1;
        private final double weight2;

        private Projection(double x, double y, double distance, int count, int point0, int point1, int point2,
                           double weight0, double weight1, double weight2) {
            this.x = x;
            this.y = y;
            this.distance = distance;
            this.count = count;
            this.point0 = point0;
            this.point1 = point1;
            this.point2 = point2;
            this.weight0 = weight0;
            this.weight1 = weight1;
            this.weight2 = weight2;
        }

        public double x() {
            return x;
        }

        public double y() {
            return y;
        }

        /** How far it is from the position that was asked for; 0 in a triangle. */
        public double distance() {
            return distance;
        }

        /** How many points it is mixed from: 1, 2 or 3. */
        public int count() {
            return count;
        }

        /** The index of a point, for i from 0 to below {@link #count}. */
        public int point(int i) {
            checkIndex(i, count);
            return i == 0 ? point0 : i == 1 ? point1 : point2;
        }

        /** How much that point counts, from 0 to 1; all together 1. Of two points, the second one's is the way from the first. */
        public double weight(int i) {
            checkIndex(i, count);
            return i == 0 ? weight0 : i == 1 ? weight1 : weight2;
        }

        /** Like {@code Projection[x=5, y=0, distance=2, 0: 0.5, 1: 0.5]}, the same in Java and JavaScript. */
        @Override
        public String toString() {
            NumberFormat f = NumberFormat.DEFAULT;
            StringBuilder b = new StringBuilder("Projection[x=" + f.format(x) + ", y=" + f.format(y) + ", distance="
                    + f.format(distance));
            for (int i = 0; i < count; i++) {
                b.append(", ").append(point(i)).append(": ").append(f.format(weight(i)));
            }
            return b.append(']').toString();
        }
    }
}
