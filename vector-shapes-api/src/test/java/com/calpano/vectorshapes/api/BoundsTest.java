package com.calpano.vectorshapes.api;

import org.junit.jupiter.api.Test;

import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Random;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

class BoundsTest {

    @Test
    void emptyHoldsNothing() {
        assertThat(Bounds.EMPTY.isEmpty()).isTrue();
        assertThat(Bounds.EMPTY.width()).isEqualTo(0);
        assertThat(Bounds.EMPTY.with(1, 2)).isEqualTo(new Bounds(1, 2, 1, 2));
        assertThat(Bounds.EMPTY.union(Bounds.of(0, 0, 2, 3))).isEqualTo(new Bounds(0, 0, 2, 3));
        assertThat(Bounds.EMPTY.grown(5).isEmpty()).isTrue();
        assertThat(new Path().bounds().isEmpty()).isTrue();
    }

    @Test
    void linesAndRelativeCommands() {
        assertThat(Path.of("M10 20 h30 v-15 l-50 5 z").bounds()).isEqualTo(new Bounds(-10, 5, 40, 20));
    }

    @Test
    void curvesExactOrByTheirControlPoints() {
        Path curve = Path.of("M0 0 C0 100 100 100 100 0");
        assertThat(curve.bounds()).isEqualTo(new Bounds(0, 0, 100, 75));
        assertThat(curve.bounds(Affine.IDENTITY, Path.Curves.CONTROL_POINTS, Path.Arcs.EXACT))
                .isEqualTo(new Bounds(0, 0, 100, 100));
        assertThat(Path.of("M0 0 Q50 100 100 0").bounds()).isEqualTo(new Bounds(0, 0, 100, 50));
        assertThat(Path.of("M0 0 Q50 100 100 0 T200 0").bounds()).isEqualTo(new Bounds(0, -50, 200, 50));
    }

    @Test
    void arcsExactOrByTheirEnds() {
        Path half = Path.of("M0 0 A50 50 0 0 1 100 0");
        Bounds exact = half.bounds();
        assertThat(exact.left()).isWithin(1e-9).of(0);
        assertThat(exact.top()).isWithin(1e-9).of(-50);
        assertThat(exact.right()).isWithin(1e-9).of(100);
        assertThat(exact.bottom()).isWithin(1e-9).of(0);
        assertThat(half.bounds(Affine.IDENTITY, Path.Curves.EXACT, Path.Arcs.END_POINTS)).isEqualTo(new Bounds(0, 0, 100, 0));
        Bounds other = Path.of("M0 0 A50 50 0 0 0 100 0").bounds();
        assertThat(other.bottom()).isWithin(1e-9).of(50);
        assertThat(other.top()).isWithin(1e-9).of(0);
    }

    @Test
    void transformsAreAppliedBeforeTheExtremesAreFound() {
        Affine rotated = Affine.translate(10, 0).times(Affine.rotate(90));
        Bounds box = Path.of("M0 0 h20 v10 h-20 z").bounds(rotated, Path.Curves.EXACT, Path.Arcs.EXACT);
        assertThat(box.left()).isWithin(1e-9).of(0);
        assertThat(box.top()).isWithin(1e-9).of(0);
        assertThat(box.right()).isWithin(1e-9).of(10);
        assertThat(box.bottom()).isWithin(1e-9).of(20);
    }

    /** Random paths under random matrices, against Java2D's tight bounds of the simplified path. */
    @Test
    void asJava2dFindsThem() {
        Random random = new Random(7);
        List<String> letters = List.of("L", "l", "H", "h", "V", "v", "C", "c", "S", "s", "Q", "q", "T", "t", "A", "a", "Z");
        for (int round = 0; round < 2000; round++) {
            StringBuilder d = new StringBuilder("M").append(n(random)).append(' ').append(n(random));
            for (int i = 0; i < 1 + random.nextInt(6); i++) {
                String letter = letters.get(random.nextInt(letters.size()));
                d.append(' ').append(letter);
                int count = switch (letter.toUpperCase()) {
                    case "H", "V" -> 1;
                    case "L", "T" -> 2;
                    case "S", "Q" -> 4;
                    case "C" -> 6;
                    case "Z" -> 0;
                    default -> -1;
                };
                if (count < 0) {
                    d.append(' ').append(1 + random.nextInt(80)).append(' ').append(1 + random.nextInt(80)).append(' ')
                            .append(random.nextInt(360)).append(' ').append(random.nextInt(2)).append(' ')
                            .append(random.nextInt(2)).append(' ').append(n(random)).append(' ').append(n(random));
                } else {
                    for (int k = 0; k < count; k++) {
                        d.append(' ').append(n(random));
                    }
                }
            }
            Affine affine = random.nextBoolean() ? Affine.IDENTITY
                    : new Affine(r(random), r(random), r(random), r(random), n(random), n(random));
            Path path = Path.of(d.toString());
            Bounds ours = path.bounds(affine, Path.Curves.EXACT, Path.Arcs.EXACT);
            Rectangle2D theirs = java2d(path.simplified(), affine).getBounds2D();
            double tolerance = 0.002 * Math.max(1, Math.max(theirs.getWidth(), theirs.getHeight()));
            String message = d + " under " + affine;
            assertWithMessage(message).that(ours.left()).isWithin(tolerance).of(theirs.getMinX());
            assertWithMessage(message).that(ours.top()).isWithin(tolerance).of(theirs.getMinY());
            assertWithMessage(message).that(ours.right()).isWithin(tolerance).of(theirs.getMaxX());
            assertWithMessage(message).that(ours.bottom()).isWithin(tolerance).of(theirs.getMaxY());
        }
    }

    private static int n(Random random) {
        return random.nextInt(201) - 100;
    }

    private static double r(Random random) {
        return random.nextInt(41) / 10.0 - 2;
    }

    private static Path2D java2d(Path simple, Affine affine) {
        Path2D.Double shape = new Path2D.Double();
        for (PathCommand command : simple.commands()) {
            List<Double> a = command.arguments();
            switch (command.type()) {
                case MOVE -> shape.moveTo(a.get(0), a.get(1));
                case LINE -> shape.lineTo(a.get(0), a.get(1));
                case CUBIC -> shape.curveTo(a.get(0), a.get(1), a.get(2), a.get(3), a.get(4), a.get(5));
                case QUADRATIC -> shape.quadTo(a.get(0), a.get(1), a.get(2), a.get(3));
                default -> shape.closePath();
            }
        }
        shape.transform(new AffineTransform(affine.a(), affine.b(), affine.c(), affine.d(), affine.e(), affine.f()));
        return shape;
    }
}
