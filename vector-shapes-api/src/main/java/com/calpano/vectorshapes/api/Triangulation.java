package com.calpano.vectorshapes.api;

/**
 * Triangles between points, as even as possible (Delaunay): no point is inside the circle through the corners of a
 * triangle. {@link #project} says which points are around a position, and how much each of them counts there;
 * {@link #naturalNeighbors} does so more smoothly.
 * <p>
 * Points are named by their index in the input. One point, two points, or all points on a line are fine; then there are
 * no triangles. Distances up to a millionth of the extent of all points count as rounding errors: a point that is so
 * little inside of a straight border is on the border, and one that is so little inside of a circle is on the circle.
 * <p>
 * With four or more points on a circle, several triangulations are equally good. The choice does not depend on the order
 * of the points.
 * <p>
 * With many points, queries are faster if they get the result for a position nearby, see
 * {@link #project(double, double, Projection)}.
 */
public final class Triangulation {

    /** What counts as a rounding error, as a part of the greater of width and height of all points. */
    static final double TOLERANCE = 1e-6;

    /** By how much a weight may be negative from rounding. For the thinnest triangles, that is up to about 1e-10. */
    private static final double WEIGHT_ERROR = 1e-9;

    /**
     * What counts as being at a point or at the border for {@link #naturalNeighbors}, as a part of the extent. Nearer to
     * the border, circles through the position get so huge that rounding errors show.
     */
    private static final double AT = 1e-8;

    final double[] points;
    /** The greater of width and height of all points. */
    final double extent;
    /** Three points for each triangle, see {@link TriangulationBuilder}. */
    final int[] triangles;
    /** For each side of a triangle the same side of its neighbor, or -1. */
    final int[] halfedges;
    /** The points along the border, closed. Where there is no area, it goes there and back: 0, 1, 2, 1. */
    final int[] hull;

    private Triangulation(double[] points, TriangulationBuilder builder) {
        this.points = points;
        this.extent = builder.extent();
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
        int triangle = walk(x, y, startOf(null));
        if (triangle >= 0) {
            return triangle;
        }
        return isClearlyOutside(x, y, onBorder(x, y, -1)) ? -1 : search(x, y);
    }

    private int startOf(Projection near) {
        // of another triangulation, it is no help, but does no harm
        return near != null && near.triangle >= 0 && near.triangle < triangleCount() ? near.triangle : triangleCount() / 2;
    }

    /**
     * Goes from triangle to triangle, each time over the side that the position is farthest behind.
     *
     * @return the triangle if the position is clearly in it, so that {@link #search} finds the same; else {@code -1 - t},
     * with t as the triangle where it gave up: at a side, at the border, or after too many steps, as rounding errors might
     * lead it in circles
     */
    private int walk(double x, double y, int start) {
        int triangle = start;
        for (int steps = triangleCount(); steps > 0; steps--) {
            int t = 3 * triangle;
            double w0 = weight(t, 0, x, y);
            double w1 = weight(t, 1, x, y);
            double w2 = 1 - w0 - w1;
            double least = Math.min(Math.min(w0, w1), w2);
            if (least > WEIGHT_ERROR) {
                return triangle;
            }
            if (!(least < -WEIGHT_ERROR)) {
                break;
            }
            // the side opposite to the corner with the least weight
            int side = t + (least == w0 ? 1 : least == w1 ? 2 : 0);
            if (halfedges[side] == -1) {
                break;
            }
            triangle = halfedges[side] / 3;
        }
        return -1 - triangle;
    }

    /** If no triangle can hold the position: it is outside of the border, and farther away than small dents reach. */
    private boolean isClearlyOutside(double x, double y, Projection border) {
        if (!(border.distance > TOLERANCE * extent)) {
            return false;
        }
        boolean inside = false;
        for (int i = 0; i < hull.length; i++) {
            int a = 2 * hull[i];
            int b = 2 * hull[(i + 1) % hull.length];
            // a ray to the right crosses the border an odd number of times from inside
            if (points[a + 1] > y != points[b + 1] > y && x < points[a]
                    + (y - points[a + 1]) / (points[b + 1] - points[a + 1]) * (points[b] - points[a])) {
                inside = !inside;
            }
        }
        return !inside;
    }

    /** Looks at all triangles, and takes the one that the position is most clearly in. */
    int search(double x, double y) {
        int best = -1;
        double bestWeight = -WEIGHT_ERROR;
        for (int t = 0; t < triangles.length; t += 3) {
            double w0 = weight(t, 0, x, y);
            double w1 = weight(t, 1, x, y);
            double least = Math.min(Math.min(w0, w1), 1 - w0 - w1);
            // not the first without a negative weight: rounding may leave none on a common side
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
        return project(x, y, null);
    }

    /**
     * The same as {@link #project(double, double)}, but faster with many points, if near another position.
     *
     * @param near a result for a position nearby, such as the one before in a movement; or null
     * @throws IllegalArgumentException if a number is not finite
     */
    public Projection project(double x, double y, Projection near) throws IllegalArgumentException {
        finite(x);
        finite(y);
        int triangle = walk(x, y, startOf(near));
        if (triangle < 0) {
            Projection border = onBorder(x, y, -1 - triangle);
            triangle = isClearlyOutside(x, y, border) ? -1 : search(x, y);
            if (triangle < 0) {
                return border;
            }
        }
        int t = 3 * triangle;
        double w0 = Math.max(0, weight(t, 0, x, y));
        double w1 = Math.max(0, weight(t, 1, x, y));
        double w2 = Math.max(0, 1 - w0 - w1);
        double sum = w0 + w1 + w2;
        return new Projection(x, y, 0, new int[]{triangles[t], triangles[t + 1], triangles[t + 2]},
                new double[]{w0 / sum, w1 / sum, w2 / sum}, triangle);
    }

    /**
     * As {@link #project}, but smoother: it mixes all <i>natural neighbors</i> of the position, often more than three. These
     * are the points that would lose a part of their area to a point at the position, if each point has the area that is
     * nearest to it. The weight is that part.
     * <p>
     * It does not depend on which triangles were chosen for points on a circle. At the border and outside of it, at a point,
     * and without triangles, the result is that of {@link #project}, or the point alone.
     *
     * @throws IllegalArgumentException if a number is not finite
     */
    public Projection naturalNeighbors(double x, double y) throws IllegalArgumentException {
        return naturalNeighbors(x, y, null);
    }

    /**
     * The same as {@link #naturalNeighbors(double, double)}, but faster with many points, if near another position.
     *
     * @param near a result for a position nearby, such as the one before in a movement; or null
     * @throws IllegalArgumentException if a number is not finite
     */
    public Projection naturalNeighbors(double x, double y, Projection near) throws IllegalArgumentException {
        finite(x);
        finite(y);
        int triangle = walk(x, y, startOf(near));
        Projection border = onBorder(x, y, triangle < 0 ? -1 - triangle : triangle);
        if (triangle < 0) {
            triangle = isClearlyOutside(x, y, border) ? -1 : search(x, y);
        }
        if (triangle < 0 || border.distance <= AT * extent) {
            return border;
        }
        for (int corner = 0; corner < 3; corner++) {
            int p = triangles[3 * triangle + corner];
            double distance = Math.sqrt(square(points[2 * p] - x) + square(points[2 * p + 1] - y));
            if (distance <= AT * extent) {
                return new Projection(points[2 * p], points[2 * p + 1], distance, new int[]{p}, new double[]{1}, triangle);
            }
        }
        NaturalNeighbors neighbors = new NaturalNeighbors(this, triangle, x, y);
        return new Projection(x, y, 0, neighbors.points(), neighbors.weights(), triangle);
    }

    /** The nearest position on the border; the triangle is only noted in it. */
    private Projection onBorder(double x, double y, int triangle) {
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
            return new Projection(bestX, bestY, distance, new int[]{bestT == 0 ? bestA : bestB}, new double[]{1},
                    triangle);
        }
        return new Projection(bestX, bestY, distance, new int[]{bestA, bestB}, new double[]{1 - bestT, bestT},
                triangle);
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
     * A position in the area of the points, as a mix of some of them: a single point, two for a position on the border
     * between them, and three for one in a triangle, or more with {@link #naturalNeighbors}. The points, each times its
     * weight, add up to the position.
     */
    public static final class Projection {

        private final double x;
        private final double y;
        private final double distance;
        private final int[] points;
        private final double[] weights;
        /** Where to start looking for a position nearby; -1 if there is none. */
        private final int triangle;

        private Projection(double x, double y, double distance, int[] points, double[] weights, int triangle) {
            this.x = x;
            this.y = y;
            this.distance = distance;
            this.points = points;
            this.weights = weights;
            this.triangle = triangle;
        }

        public double x() {
            return x;
        }

        public double y() {
            return y;
        }

        /** How far it is from the position that was asked for; 0 if that is mixed from three points or more. */
        public double distance() {
            return distance;
        }

        /** How many points it is mixed from. */
        public int count() {
            return points.length;
        }

        /** The index of a point, for i from 0 to below {@link #count}. Three or more are in order around the position. */
        public int point(int i) {
            checkIndex(i, points.length);
            return points[i];
        }

        /** How much that point counts, from 0 to 1; all together 1. Of two points, the second one's is the way from the first. */
        public double weight(int i) {
            checkIndex(i, points.length);
            return weights[i];
        }

        /** Like {@code Projection[x=5, y=0, distance=2, 0: 0.5, 1: 0.5]}, the same in Java and JavaScript. */
        @Override
        public String toString() {
            NumberFormat f = NumberFormat.DEFAULT;
            StringBuilder b = new StringBuilder("Projection[x=" + f.format(x) + ", y=" + f.format(y) + ", distance="
                    + f.format(distance));
            for (int i = 0; i < points.length; i++) {
                b.append(", ").append(point(i)).append(": ").append(f.format(weight(i)));
            }
            return b.append(']').toString();
        }
    }
}
