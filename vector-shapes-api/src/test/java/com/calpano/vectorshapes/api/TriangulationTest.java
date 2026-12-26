package com.calpano.vectorshapes.api;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TriangulationTest {

    @Test
    void onePoint() {
        Triangulation t = Triangulation.of(3, 4);
        assertThat(t.triangleCount()).isEqualTo(0);
        assertThat(t.triangleAt(3, 4)).isEqualTo(-1);
        assertThat(t.project(0, 0).toString()).isEqualTo("Projection[x=3, y=4, distance=5, 0: 1]");
    }

    @Test
    void twoPoints() {
        Triangulation t = Triangulation.of(0, 0, 10, 0);
        assertThat(t.triangleCount()).isEqualTo(0);
        assertThat(t.project(2.5, 3).toString()).isEqualTo("Projection[x=2.5, y=0, distance=3, 0: 0.75, 1: 0.25]");
        assertThat(t.project(-3, 4).toString()).isEqualTo("Projection[x=0, y=0, distance=5, 0: 1]");
        assertThat(t.project(13, 4).toString()).isEqualTo("Projection[x=10, y=0, distance=5, 1: 1]");
    }

    @Test
    void lineInAnyDirectionAndOrder() {
        double[][] directions = {{100, 0}, {0, 100}, {100, 30}, {1 / 3.0, -0.7}, {-1e-5, 2e-5}, {1e9, 1e8}};
        int[] steps = {3, 0, 1, 4, 2};
        for (double[] d : directions) {
            for (double noise : new double[]{0, 1e-13, -1e-9, 1e-7}) {
                double[] points = new double[10];
                for (int i = 0; i < 5; i++) {
                    double off = i % 2 == 0 ? 0 : noise;
                    points[2 * i] = 7 * d[0] + steps[i] * d[0] - off * d[1];
                    points[2 * i + 1] = steps[i] * d[1] + off * d[0];
                }
                check(points);
                Triangulation t = Triangulation.of(points);
                assertThat(t.triangleCount()).isEqualTo(0);
                assertThat(t.hull).hasLength(8);
                // beside the middle between steps 1 and 2
                Triangulation.Projection p = t.project(8.5 * d[0] - 3 * d[1], 1.5 * d[1] + 3 * d[0]);
                assertThat(p.count()).isEqualTo(2);
                assertThat(p.point(0) + p.point(1)).isEqualTo(2 + 4);
                assertThat(p.weight(0)).isWithin(1e-6).of(0.5);
            }
        }
    }

    @Test
    void triangle() {
        Triangulation t = Triangulation.of(0, 0, 10, 0, 0, 10);
        assertThat(t.triangleCount()).isEqualTo(1);
        Triangulation.Projection p = t.project(2, 3);
        assertThat(p.count()).isEqualTo(3);
        assertThat(p.distance()).isEqualTo(0);
        double[] weights = new double[3];
        for (int i = 0; i < 3; i++) {
            weights[p.point(i)] = p.weight(i);
        }
        assertThat(weights).usingTolerance(1e-12).containsExactly(new double[]{0.5, 0.2, 0.3}).inOrder();
        assertThat(t.project(10, 10).toString()).contains("x=5, y=5");
        assertThrows(IndexOutOfBoundsException.class, () -> t.project(-1, -1).weight(1));
        assertThrows(IndexOutOfBoundsException.class, () -> t.trianglePoint(1, 0));
    }

    /** With exact arithmetic, the border goes past the middle point, and above it the outer ones are mixed. */
    @Test
    void roundingErrorsDoNotHideAPointOfTheBorder() {
        for (double y : new double[]{0.3, 0.1 + 0.2, 0.3 + 1e-9, 0.3 - 1e-9, 0.3 + 1e-5}) {
            double[] points = {0, 0.3, 100, y, 200, 0.3, 0, 100, 100, 100, 200, 100};
            check(points);
            Triangulation.Projection p = Triangulation.of(points).project(100, -20);
            // a tiny dent is nearest a little beside the point, so that a neighbor may count almost nothing
            double weight = 0;
            for (int i = 0; i < p.count(); i++) {
                weight += p.point(i) == 1 ? p.weight(i) : 0;
            }
            assertThat(weight).isWithin(1e-6).of(1);
        }
        // but this is a dent
        assertThat(Triangulation.of(0, 0, 100, 1, 200, 0, 100, 100).project(100, -20).count()).isEqualTo(2);
    }

    @Test
    void coincidentPoints() {
        CoincidentPointsException e = assertThrows(CoincidentPointsException.class,
                () -> Triangulation.of(5, 5, 1, 1, 5, 5, 1, 1));
        assertThat(e.first()).isEqualTo(0);
        assertThat(e.second()).isEqualTo(2);
        assertThrows(CoincidentPointsException.class, () -> Triangulation.of(1, 2, 1, 2));
        assertThrows(CoincidentPointsException.class, () -> Triangulation.of(0, 0, 1000, 0, 1000, 0.0005));
        assertThat(Triangulation.of(0, 0, 1000, 0, 1000, 0.002).triangleCount()).isEqualTo(1);
    }

    @Test
    void refusesWhatIsNoPoint() {
        assertThrows(IllegalArgumentException.class, Triangulation::of);
        assertThrows(IllegalArgumentException.class, () -> Triangulation.of(1, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> Triangulation.of(1, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> Triangulation.of(1, 2).project(0, Double.POSITIVE_INFINITY));
    }

    /** From the tests of Dragology: a walk from triangle to triangle went in circles here. */
    @Test
    void positionOnACommonSide() {
        double[] points = {9.01083591331269, 88.32164948453608, 183.45574819401446, 88.32164948453608,
                183.45574819401446, 217.04962875914748, 281.5810113519092, 217.04962875914748, 9.01083591331269,
                270.05740077987286, 168.35955386203065, 270.05740077987286, 256.4206874652695, 270.05740077987286,
                256.4206874652695, 347.62053140436154, 327.62136222910215, 88.32164948453608, 420.53715170278633,
                88.32164948453608, 463.42136222910216, 88.32164948453608, 463.42136222910216, 135.81134020618555,
                327.62136222910215, 217.23917525773197, 424.4937306501548, 217.23917525773197, 477.3332043343653,
                217.23917525773197};
        check(points);
        assertThat(Triangulation.of(points).triangleAt(423.174871001032, 174.26666666666668)).isNotEqualTo(-1);
    }

    @Test
    void randomPoints() {
        Random random = new Random(1);
        for (int run = 0; run < 1500; run++) {
            double[] points = new double[2 * (1 + random.nextInt(25))];
            double scale = Math.pow(10, random.nextInt(9) - 4);
            double shift = random.nextInt(3) * scale;
            for (int i = 0; i < points.length; i++) {
                points[i] = shift + scale * random.nextDouble();
            }
            check(points);
        }
    }

    /** Parts of grids, turned and skewed, with noise from none to beyond the tolerance. */
    @Test
    void randomGrids() {
        Random random = new Random(2);
        double[] noises = {0, 1e-15, 1e-12, 1e-8, 1e-7, 1e-6, 3e-6, 1e-5, 1e-3};
        for (int run = 0; run < 4000; run++) {
            int columns = 1 + random.nextInt(6);
            int rows = 1 + random.nextInt(5);
            double noise = noises[random.nextInt(noises.length)];
            Affine affine = Affine.rotate(random.nextInt(4) * 15).times(Affine.skewX(random.nextInt(2) * 20))
                    .times(Affine.scale(10, 10 + random.nextInt(2) * 7.3));
            double[] points = new double[2 * columns * rows];
            int length = 0;
            for (int i = 0; i < columns * rows; i++) {
                if (length == 0 || random.nextInt(5) > 0) {
                    double x = i % columns + noise * (random.nextDouble() - 0.5);
                    double y = i / columns + noise * (random.nextDouble() - 0.5);
                    points[length++] = affine.x(x, y);
                    points[length++] = affine.y(x, y);
                }
            }
            check(Arrays.copyOf(points, length));
        }
    }

    @Test
    void gridsKeepTheirDiagonals() {
        Random random = new Random(3);
        for (int run = 0; run < 2000; run++) {
            int columns = 2 + random.nextInt(5);
            int rows = 2 + random.nextInt(5);
            double width = 20 + 100 * random.nextDouble();
            double height = 20 + 100 * random.nextDouble();
            double[] points = new double[2 * columns * rows];
            double[] noisy = new double[points.length];
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < columns * rows; i++) {
                points[2 * i] = i % columns * width;
                points[2 * i + 1] = i / columns * height;
                noisy[2 * i] = 300 + points[2 * i] + 1e-9 * random.nextDouble();
                noisy[2 * i + 1] = 200 + points[2 * i + 1] + 1e-9 * random.nextDouble();
                order.add(i);
            }
            Set<String> expected = triangles(points, order);
            assertThat(expected).hasSize(2 * (columns - 1) * (rows - 1));
            Collections.shuffle(order, random);
            assertThat(triangles(points, order)).isEqualTo(expected);
            assertThat(triangles(noisy, order)).isEqualTo(expected);
        }
    }

    @Test
    void manyPoints() {
        Random random = new Random(4);
        double[] scattered = random.doubles(4000).toArray();
        double[] grid = new double[4000];
        double[] circle = new double[4000];
        for (int i = 0; i < 2000; i++) {
            grid[2 * i] = i % 50 + 1e-9 * random.nextDouble();
            grid[2 * i + 1] = i / 50 + 1e-9 * random.nextDouble();
            circle[2 * i] = Math.cos(i * Math.PI / 1000);
            circle[2 * i + 1] = Math.sin(i * Math.PI / 1000);
        }
        for (double[] points : new double[][]{scattered, grid, circle}) {
            Triangulation t = Triangulation.of(points);
            checkMesh(t, points, points == grid ? 49 : 2, "many points");
            checkHints(t, points, random, 2000);
        }
        scattered[3998] = scattered[2000];
        scattered[3999] = scattered[2001] + 1e-8;
        assertThat(assertThrows(CoincidentPointsException.class, () -> Triangulation.of(scattered)).first()).isEqualTo(1000);
    }

    @Test
    void hintsChangeNothing() {
        Random random = new Random(5);
        double[] noises = {0, 1e-12, 1e-8, 1e-6, 1e-5, 1e-3, 0.3};
        for (int run = 0; run < 3000; run++) {
            int columns = 1 + random.nextInt(7);
            double noise = noises[random.nextInt(noises.length)];
            double[] points = new double[2 * columns * (1 + random.nextInt(7))];
            for (int i = 0; i < points.length / 2; i++) {
                points[2 * i] = i % columns + noise * random.nextDouble();
                points[2 * i + 1] = i / columns + noise * random.nextDouble();
            }
            checkHints(Triangulation.of(points), points, random, 40);
        }
    }

    /** Positions anywhere and at sides, with the result before as a hint, against a search in all triangles. */
    private static void checkHints(Triangulation t, double[] points, Random random, int positions) {
        Triangulation.Projection near = null;
        for (int i = 0; i < positions; i++) {
            int a = random.nextInt(points.length / 2);
            int b = random.nextInt(points.length / 2);
            double part = i % 5 == 0 ? 0.5 : 3 * random.nextDouble() - 1;
            double off = i % 2 == 0 ? 0 : Math.pow(10, -9 * random.nextDouble());
            double x = points[2 * a] + part * (points[2 * b] - points[2 * a]) + off;
            double y = points[2 * a + 1] + part * (points[2 * b + 1] - points[2 * a + 1]) - off;
            String at = x + " " + y;
            assertWithMessage(at).that(t.triangleAt(x, y)).isEqualTo(t.search(x, y));
            Triangulation.Projection p = t.project(x, y, near);
            assertWithMessage(at).that(p.count() == 3).isEqualTo(t.search(x, y) != -1);
            assertWithMessage(at).that(p.toString()).isEqualTo(t.project(x, y).toString());
            near = t.naturalNeighbors(x, y, i % 3 == 0 ? near : p);
            assertWithMessage(at).that(near.toString()).isEqualTo(t.naturalNeighbors(x, y).toString());
        }
    }

    /** The triangles of the points, given in that order, but named by their index in the array. */
    private static Set<String> triangles(double[] points, List<Integer> order) {
        double[] ordered = new double[points.length];
        for (int i = 0; i < order.size(); i++) {
            ordered[2 * i] = points[2 * order.get(i)];
            ordered[2 * i + 1] = points[2 * order.get(i) + 1];
        }
        Triangulation t = Triangulation.of(ordered);
        Set<String> triangles = new TreeSet<>();
        for (int i = 0; i < t.triangleCount(); i++) {
            int[] corners = {order.get(t.trianglePoint(i, 0)), order.get(t.trianglePoint(i, 1)), order.get(t.trianglePoint(i, 2))};
            Arrays.sort(corners);
            triangles.add(Arrays.toString(corners));
        }
        return triangles;
    }

    private static void check(double[] points) {
        String message = Arrays.toString(points);
        Triangulation t = Triangulation.of(points);
        int n = points.length / 2;
        Bounds bounds = Bounds.EMPTY;
        for (int i = 0; i < n; i++) {
            bounds = bounds.with(points[2 * i], points[2 * i + 1]);
        }
        double extent = Math.max(bounds.width(), bounds.height());

        checkMesh(t, points, extent, message);
        for (int i = 0; i < n; i++) {
            Triangulation.Projection p = t.project(points[2 * i], points[2 * i + 1]);
            double weight = 0;
            for (int j = 0; j < p.count(); j++) {
                weight += p.point(j) == i ? p.weight(j) : 0;
            }
            assertWithMessage("at point %s of %s", i, message).that(weight).isWithin(1e-5).of(1);
        }
        for (int i = -2; i <= 12; i++) {
            for (int j = -2; j <= 12; j++) {
                double size = extent == 0 ? 1 : extent;
                checkProjection(t, points, bounds.left() + size * i / 10, bounds.top() + size * j / 10, size, message);
            }
        }
    }

    private static void checkMesh(Triangulation t, double[] points, double extent, String message) {
        double area = 0;
        for (int side = 0; side < t.triangles.length; side++) {
            int other = t.halfedges[side];
            if (other != -1) {
                assertWithMessage(message).that(t.halfedges[other]).isEqualTo(side);
                assertWithMessage(message).that(t.triangles[other]).isEqualTo(t.triangles[next(side)]);
                assertWithMessage(message).that(t.triangles[next(other)]).isEqualTo(t.triangles[side]);
            }
        }
        for (int i = 0; i < t.triangles.length; i += 3) {
            int a = t.triangles[i];
            int b = t.triangles[i + 1];
            int c = t.triangles[i + 2];
            double turn = turn(points, a, b, c);
            assertWithMessage(message).that(turn).isGreaterThan(0);
            area += turn;
            for (int d = 0; d < points.length / 2; d++) {
                if (d != a && d != b && d != c) {
                    // relative to the size of the terms, as for a point beside a side the circle is huge
                    assertWithMessage("%s in circle of %s %s %s: %s", d, a, b, c, message)
                            .that(inCircle(points, a, b, c, d) / Math.pow(extent, 4)).isLessThan(1e-5);
                }
            }
        }
        double hullArea = 0;
        for (int i = 0; i < t.hull.length; i++) {
            hullArea += turn(points, t.hull[0], t.hull[i], t.hull[(i + 1) % t.hull.length]);
        }
        assertWithMessage(message).that(Math.abs(area - hullArea)).isAtMost(1e-9 * extent * extent);
    }

    private static int next(int side) {
        return side % 3 == 2 ? side - 2 : side + 1;
    }

    private static double turn(double[] p, int a, int b, int c) {
        return (p[2 * b] - p[2 * a]) * (p[2 * c + 1] - p[2 * a + 1]) - (p[2 * b + 1] - p[2 * a + 1]) * (p[2 * c] - p[2 * a]);
    }

    private static double inCircle(double[] p, int a, int b, int c, int d) {
        return square(p, a, d) * turn(p, d, b, c) + square(p, b, d) * turn(p, d, c, a) + square(p, c, d) * turn(p, d, a, b);
    }

    private static double square(double[] p, int a, int b) {
        return Math.pow(p[2 * a] - p[2 * b], 2) + Math.pow(p[2 * a + 1] - p[2 * b + 1], 2);
    }

    /** Compares with the nearest of all segments between any two points, and with all triangles of any three. */
    private static void checkProjection(Triangulation t, double[] points, double x, double y, double size, String message) {
        int n = points.length / 2;
        double[] p = Arrays.copyOf(points, points.length + 2);
        p[2 * n] = x;
        p[2 * n + 1] = y;
        double distance = Math.sqrt(square(p, 0, n));
        for (int a = 0; a < n; a++) {
            for (int b = a + 1; b < n; b++) {
                distance = Math.min(distance, java.awt.geom.Line2D.ptSegDist(p[2 * a], p[2 * a + 1], p[2 * b], p[2 * b + 1], x, y));
                for (int c = b + 1; c < n && distance > 0; c++) {
                    double ab = turn(p, a, b, n);
                    double bc = turn(p, b, c, n);
                    double ca = turn(p, c, a, n);
                    // triangles without a real area have random signs, and the segments cover them
                    boolean real = Math.abs(ab + bc + ca) > 1e-9 * size * size;
                    if (real && (ab > 0 && bc > 0 && ca > 0 || ab < 0 && bc < 0 && ca < 0)) {
                        distance = 0;
                    }
                }
            }
        }
        Triangulation.Projection q = t.project(x, y);
        String at = x + " " + y + " " + q + " of " + message;
        assertWithMessage(at).that(q.distance()).isWithin(3e-6 * size).of(distance);
        assertWithMessage(at).that(Math.hypot(q.x() - x, q.y() - y)).isWithin(1e-9 * size).of(q.distance());
        assertWithMessage(at).that(q.count() == 3).isEqualTo(t.triangleAt(x, y) != -1);
        double sum = 0;
        double mixedX = 0;
        double mixedY = 0;
        for (int i = 0; i < q.count(); i++) {
            assertWithMessage(at).that(q.weight(i)).isAtLeast(0);
            sum += q.weight(i);
            mixedX += q.weight(i) * points[2 * q.point(i)];
            mixedY += q.weight(i) * points[2 * q.point(i) + 1];
        }
        assertWithMessage(at).that(sum).isWithin(1e-12).of(1);
        assertWithMessage(at).that(mixedX).isWithin(1e-8 * size).of(q.x());
        assertWithMessage(at).that(mixedY).isWithin(1e-8 * size).of(q.y());
    }
}
