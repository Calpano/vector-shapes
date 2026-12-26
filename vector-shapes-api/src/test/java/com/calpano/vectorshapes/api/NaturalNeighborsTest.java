package com.calpano.vectorshapes.api;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NaturalNeighborsTest {

    @Test
    void oneTriangleGivesItsBarycentricWeights() {
        Triangulation t = Triangulation.of(0, 0, 10, 0, 0, 10);
        assertThat(weights(t.naturalNeighbors(2, 3), 3)).usingTolerance(1e-12).containsExactly(new double[]{0.5, 0.2, 0.3})
                .inOrder();
    }

    @Test
    void centerOfAPolygonGivesEqualWeights() {
        for (int n = 3; n <= 24; n++) {
            double[] points = new double[2 * n];
            double[] equal = new double[n];
            for (int i = 0; i < n; i++) {
                points[2 * i] = 50 + 40 * Math.cos(2 * Math.PI * i / n);
                points[2 * i + 1] = 70 + 40 * Math.sin(2 * Math.PI * i / n);
                equal[i] = 1.0 / n;
            }
            assertThat(weights(Triangulation.of(points).naturalNeighbors(50, 70), n)).usingTolerance(1e-9)
                    .containsExactly(equal).inOrder();
        }
    }

    @Test
    void likeTheProjectionAtTheBorderAndOutside() {
        double[][] inputs = {{5, 5}, {0, 0, 10, 10}, {0, 0, 20, 0, 10, 0}, {0, 0, 10, 0, 10, 10, 0, 10, 4, 5}};
        for (double[] input : inputs) {
            Triangulation t = Triangulation.of(input);
            for (double[] q : new double[][]{{-3, 4}, {3, -8}, {30, 30}, {5, -2}}) {
                assertThat(t.naturalNeighbors(q[0], q[1]).toString()).isEqualTo(t.project(q[0], q[1]).toString());
            }
        }
        Triangulation square = Triangulation.of(0, 0, 10, 0, 10, 10, 0, 10, 4, 5);
        assertThat(square.naturalNeighbors(4, 5).toString()).isEqualTo("Projection[x=4, y=5, distance=0, 4: 1]");
        assertThat(square.naturalNeighbors(2.5, 0).toString())
                .isEqualTo("Projection[x=2.5, y=0, distance=0, 0: 0.75, 1: 0.25]");
        assertThrows(IllegalArgumentException.class, () -> square.naturalNeighbors(Double.NaN, 0));
    }

    /** Areas from cutting planes, without any triangles. */
    @Test
    void sameAsAreasOfCells() {
        Random random = new Random(1);
        int compared = 0;
        for (int run = 0; run < 1500; run++) {
            double[] points = run % 2 == 0 ? random(random) : grid(random, run % 4 == 1 ? 0 : 1e-9);
            Triangulation t = Triangulation.of(points);
            for (int i = 0; i < 10; i++) {
                double x = 100 * random.nextDouble();
                double y = 100 * random.nextDouble();
                double[] expected = t.triangleAt(x, y) == -1 ? null : areas(points, x, y);
                if (expected != null) {
                    compared++;
                    assertWithMessage("%s %s of %s", x, y, Arrays.toString(points)).that(weights(t.naturalNeighbors(x, y), points.length / 2))
                            .usingTolerance(1e-5).containsExactly(expected).inOrder();
                }
            }
        }
        assertThat(compared).isGreaterThan(5000);
    }

    /** Everywhere, and also at a point, at a side, and at the border, from both sides and at any small distance. */
    @Test
    void weightsMixThePositionAndDoNotJump() {
        Random random = new Random(2);
        double[] noises = {0, 1e-12, 1e-7, 1e-6, 1e-5, 1e-4, 1e-3, 0.1};
        for (int run = 0; run < 6000; run++) {
            double[] points = run % 3 == 0 ? random(random) : grid(random, noises[random.nextInt(noises.length)]);
            Triangulation t = Triangulation.of(points);
            for (int i = 0; i < 20; i++) {
                double part = i % 4 == 0 ? 0 : random.nextDouble();
                int a = random.nextInt(points.length / 2);
                int b = random.nextInt(points.length / 2);
                double off = Math.pow(10, -13 * random.nextDouble());
                double angle = 7 * random.nextDouble();
                double x = points[2 * a] * (1 - part) + points[2 * b] * part + off * Math.cos(angle);
                double y = points[2 * a + 1] * (1 - part) + points[2 * b + 1] * part + off * Math.sin(angle);
                double[] w = checked(t, points, x, y);
                double step = 1e-7;
                double[] beside = checked(t, points, x + step * Math.cos(3 * angle), y + step * Math.sin(3 * angle));
                assertWithMessage("beside %s %s of %s", x, y, Arrays.toString(points)).that(beside).usingTolerance(2e-3)
                        .containsExactly(w).inOrder();
            }
        }
    }

    private static double[] checked(Triangulation t, double[] points, double x, double y) {
        Triangulation.Projection p = t.naturalNeighbors(x, y);
        String at = x + " " + y + " " + p + " of " + Arrays.toString(points);
        double sum = 0;
        double mixedX = 0;
        double mixedY = 0;
        for (int i = 0; i < p.count(); i++) {
            assertWithMessage(at).that(p.weight(i)).isAtLeast(0);
            sum += p.weight(i);
            mixedX += p.weight(i) * points[2 * p.point(i)];
            mixedY += p.weight(i) * points[2 * p.point(i) + 1];
        }
        assertWithMessage(at).that(sum).isWithin(1e-12).of(1);
        assertWithMessage(at).that(mixedX).isWithin(1e-3).of(p.x());
        assertWithMessage(at).that(mixedY).isWithin(1e-3).of(p.y());
        assertWithMessage(at).that(p.distance()).isWithin(1e-3).of(t.project(x, y).distance());
        return weights(p, points.length / 2);
    }

    private static double[] weights(Triangulation.Projection p, int count) {
        double[] weights = new double[count];
        for (int i = 0; i < p.count(); i++) {
            weights[p.point(i)] = p.weight(i);
        }
        return weights;
    }

    private static double[] random(Random random) {
        double[] points = new double[2 * (3 + random.nextInt(20))];
        for (int i = 0; i < points.length; i++) {
            points[i] = 100 * random.nextDouble();
        }
        return points;
    }

    private static double[] grid(Random random, double noise) {
        int columns = 2 + random.nextInt(4);
        int rows = 2 + random.nextInt(4);
        double[] points = new double[2 * columns * rows];
        for (int i = 0; i < columns * rows; i++) {
            points[2 * i] = 100.0 * (i % columns) / (columns - 1) + noise * (random.nextDouble() - 0.5);
            points[2 * i + 1] = 80.0 * (i / columns) / (rows - 1) + noise * (random.nextDouble() - 0.5);
        }
        return points;
    }

    /** What the cell of the position takes from each point; null if the cell is too large to compute it well. */
    private static double[] areas(double[] points, double x, double y) {
        int n = points.length / 2;
        double far = 1e5;
        double[] cell = {-far, -far, far, -far, far, far, -far, far};
        for (int i = 0; i < n; i++) {
            cell = nearer(cell, 0, 0, points[2 * i] - x, points[2 * i + 1] - y);
        }
        for (double corner : cell) {
            if (Math.abs(corner) > 1e4) {
                return null;
            }
        }
        double[] areas = new double[n];
        for (int i = 0; i < n; i++) {
            double[] part = cell;
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    part = nearer(part, points[2 * i] - x, points[2 * i + 1] - y, points[2 * j] - x, points[2 * j + 1] - y);
                }
            }
            areas[i] = area(part) / area(cell);
        }
        return areas;
    }

    /** The part of a polygon that is nearer to a than to b. */
    private static double[] nearer(double[] polygon, double ax, double ay, double bx, double by) {
        double[] result = new double[2 * polygon.length + 4];
        int length = 0;
        for (int i = 0; i < polygon.length; i += 2) {
            double px = polygon[i];
            double py = polygon[i + 1];
            double qx = polygon[(i + 2) % polygon.length];
            double qy = polygon[(i + 3) % polygon.length];
            double p = side(px, py, ax, ay, bx, by);
            double q = side(qx, qy, ax, ay, bx, by);
            if (p <= 0) {
                result[length++] = px;
                result[length++] = py;
            }
            if (p < 0 && q > 0 || p > 0 && q < 0) {
                result[length++] = px + (qx - px) * p / (p - q);
                result[length++] = py + (qy - py) * p / (p - q);
            }
        }
        return Arrays.copyOf(result, length);
    }

    private static double side(double x, double y, double ax, double ay, double bx, double by) {
        return (x - (ax + bx) / 2) * (bx - ax) + (y - (ay + by) / 2) * (by - ay);
    }

    private static double area(double[] polygon) {
        double area = 0;
        for (int i = 0; i < polygon.length; i += 2) {
            area += polygon[i] * polygon[(i + 3) % polygon.length] - polygon[i + 1] * polygon[(i + 2) % polygon.length];
        }
        return area / 2;
    }
}
