package com.calpano.vectorshapes.api;

import org.junit.jupiter.api.Test;

import java.awt.geom.AffineTransform;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PathTest {

    @Test
    void isReadAndWrittenAsText() {
        assertThat(new Path().moveTo(1, 2).lineBy(3, 0.5).close().toString()).isEqualTo("M1 2 l3 0.5 Z");
        assertThat(Path.of("M0 0h8v4z").toString()).isEqualTo("M0 0 h8 v4 z");
        assertThat(Path.of("M0.125 0").toText(NumberFormat.decimals(1))).isEqualTo("M0.1 0");
        assertThrows(IllegalArgumentException.class, () -> Path.of("L1 1"));
    }

    @Test
    void aCopyIsIndependent() {
        Path path = Path.of("M0 0");
        Path copy = path.copy();
        path.lineTo(1, 1);
        assertThat(copy.commands()).hasSize(1);
    }

    @Test
    void simplifiedHasNoRelativeAndNoShortCommands() {
        assertThat(Path.of("m1 1h8v4zl1 1").simplified().toString()).isEqualTo("M1 1 L9 1 L9 5 Z L2 2");
        assertThat(Path.of("M0 0C1 1 2 1 3 0s2-1 3 0").simplified().toString()).isEqualTo("M0 0 C1 1 2 1 3 0 C4 -1 5 -1 6 0");
        assertThat(Path.of("M0 0q1 1 2 0t2 0T6 0").simplified().toString()).isEqualTo("M0 0 Q1 1 2 0 Q3 -1 4 0 Q5 1 6 0");
        // Nothing to mirror: the control point is the current one.
        assertThat(Path.of("M2 0S2 1 3 0M5 5T6 6").simplified().toString()).isEqualTo("M2 0 C2 0 2 1 3 0 M5 5 Q5 5 6 6");
        assertThat(Path.of("M0 0A0 5 0 0 1 3 3a1 1 0 0 1 0 0").simplified().toString()).isEqualTo("M0 0 L3 3");
        assertThrows(IllegalArgumentException.class, () -> new Path().lineTo(1, 1).simplified());
    }

    /** All points of arcs are on their ellipse, and go around it the right way and as far as they should. */
    @Test
    void arcsBecomeCurves() {
        double cx = 10;
        double cy = 20;
        for (double[] radii : List.of(new double[] {5, 5}, new double[] {8, 3})) {
            for (double degrees : new double[] {0, 30, 200}) {
                for (double from : new double[] {0, 1, 4}) {
                    for (double turn : new double[] {0.5, 3, 4, 6, -0.5, -3, -5}) {
                        AffineTransform toUnit = new AffineTransform();
                        toUnit.scale(1 / radii[0], 1 / radii[1]);
                        toUnit.rotate(-Math.toRadians(degrees));
                        toUnit.translate(-cx, -cy);
                        double[] a = point(cx, cy, radii, degrees, from);
                        double[] b = point(cx, cy, radii, degrees, from + turn);
                        Path path = new Path().moveTo(a[0], a[1])
                                .arcTo(radii[0], radii[1], degrees, Math.abs(turn) > Math.PI, turn > 0, b[0], b[1]).simplified();
                        String name = path + " for " + turn;
                        double angle = from;
                        double[] p = a;
                        for (PathCommand c : path.commands().subList(1, path.commands().size())) {
                            List<Double> x = c.arguments();
                            for (int i = 1; i <= 8; i++) {
                                double t = i / 8.0;
                                double s = 1 - t;
                                double[] q = new double[2];
                                for (int k = 0; k < 2; k++) {
                                    q[k] = s * s * s * p[k] + 3 * s * s * t * x.get(k) + 3 * s * t * t * x.get(k + 2) + t * t * t * x.get(k + 4);
                                }
                                toUnit.transform(q, 0, q, 0, 1);
                                assertWithMessage(name).that(Math.hypot(q[0], q[1])).isWithin(0.001).of(1);
                                double next = Math.atan2(q[1], q[0]);
                                double step = Math.IEEEremainder(next - angle, 2 * Math.PI);
                                assertWithMessage(name).that(Math.signum(step)).isEqualTo(Math.signum(turn));
                                angle += step;
                            }
                            p = new double[] {x.get(4), x.get(5)};
                        }
                        assertWithMessage(name).that(angle).isWithin(0.001).of(from + turn);
                    }
                }
            }
        }
    }

    private static double[] point(double cx, double cy, double[] radii, double degrees, double angle) {
        double x = radii[0] * Math.cos(angle);
        double y = radii[1] * Math.sin(angle);
        double r = Math.toRadians(degrees);
        return new double[] {cx + x * Math.cos(r) - y * Math.sin(r), cy + x * Math.sin(r) + y * Math.cos(r)};
    }

    @Test
    void radiiThatAreTooSmallGrow() {
        Path half = Path.of("M0 0A1 1 0 0 1 10 0").simplified();
        assertThat(half.commands()).hasSize(3);
        // The middle of the half circle, at the top.
        assertThat(half.commands().get(1).arguments().get(4)).isWithin(1e-9).of(5);
        assertThat(half.commands().get(1).arguments().get(5)).isWithin(1e-9).of(-5);
    }

    @Test
    void aShapeIsMadeOfAreas() {
        Shape square = Shape.of(8, 8, "M0 0h8v8h-8z");
        assertThat(square.layers()).hasSize(1);
        assertThat(square.layers().get(0).color()).isNull();
        assertThat(square.layers().get(0).opacity()).isEqualTo(1.0);
    }
}
