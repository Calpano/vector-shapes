package com.calpano.vectorshapes.api;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

/** Moving paths by matrices, and joining them. */
class PathTransformTest {

    @Test
    void kindsStayWhereTheMatrixAllows() {
        Path path = Path.of("M1 2 h3 V7 c1 1 2 2 3 3 s1 1 2 2 Q5 5 6 6 t1 1 Z");
        Affine glyph = Affine.translate(100, 50).times(Affine.scale(2, -2));
        assertThat(path.transformed(glyph).toString())
                .isEqualTo("M102 46 h6 V36 c2 -2 4 -4 6 -6 s2 -2 4 -4 Q110 40 112 38 t2 -2 Z");
        assertThat(path.toString()).isEqualTo("M1 2 h3 V7 c1 1 2 2 3 3 s1 1 2 2 Q5 5 6 6 t1 1 Z");
    }

    @Test
    void horizontalAndVerticalBecomeLinesUnderSkew() {
        Path path = Path.of("M1 2 H5 v3 h-1 V0");
        assertThat(path.transformed(new Affine(1, 0, 0.5, 1, 10, 0)).toString())
                .isEqualTo("M12 2 L16 2 l1.5 3 l-1 0 L14 0");
    }

    @Test
    void aRelativeMoveAtTheStartIsShifted() {
        assertThat(Path.of("m10 10 l5 0 z m1 1 l1 0").transformed(Affine.translate(100, 0)).toString())
                .isEqualTo("m110 10 l5 0 z m1 1 l1 0");
    }

    @Test
    void mirroringTurnsTheSweep() {
        Path arc = Path.of("M0 0 A10 10 0 0 1 20 0");
        assertThat(arc.transformed(Affine.scale(1, -1)).toString()).isEqualTo("M0 0 A10 10 0 0 0 20 0");
        assertThat(arc.bounds().top()).isWithin(1e-9).of(-10);
        assertThat(arc.transformed(Affine.scale(1, -1)).bounds().bottom()).isWithin(1e-9).of(10);
    }

    @Test
    void ellipsesGetNewAxes() {
        Path arc = Path.of("M0 0 a20 10 0 0 1 40 0");
        assertThat(arc.transformed(Affine.rotate(90)).toString()).isEqualTo("M0 0 a20 10 90 0 1 0 40");
        assertThat(arc.transformed(Affine.scale(1, 4)).toString()).isEqualTo("M0 0 a20 40 0 0 1 40 0");
        assertThat(Path.of("M0 0 A20 10 270 1 0 5 5").transformed(Affine.IDENTITY).toString())
                .isEqualTo("M0 0 A20 10 270 1 0 5 5");
    }

    /** Random paths under random matrices: the box of the moved path is the box after the matrix. */
    @Test
    void movedPathsHaveTheBoxAfterTheMatrix() {
        Random random = new Random(11);
        List<String> letters = List.of("M", "m", "L", "l", "H", "h", "V", "v", "C", "c", "S", "s", "Q", "q", "T", "t",
                "A", "a", "Z");
        int checked = 0;
        for (int round = 0; round < 3000; round++) {
            StringBuilder d = new StringBuilder(random.nextBoolean() ? "M" : "m").append(n(random)).append(' ')
                    .append(n(random));
            for (int i = 0; i < 1 + random.nextInt(8); i++) {
                String letter = letters.get(random.nextInt(letters.size()));
                d.append(' ').append(letter);
                int count = switch (letter.toUpperCase()) {
                    case "H", "V" -> 1;
                    case "M", "L", "T" -> 2;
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
            Path path = Path.of(d.toString());
            assertWithMessage(d.toString()).that(path.transformed(Affine.IDENTITY).toString())
                    .isEqualTo(path.toString());
            Affine affine = new Affine(r(random), r(random), r(random), r(random), n(random), n(random));
            if (Math.abs(affine.a() * affine.d() - affine.b() * affine.c()) < 0.01) {
                continue;
            }
            checked++;
            Bounds expected = path.bounds(affine, Path.Curves.EXACT, Path.Arcs.EXACT);
            Bounds moved = path.transformed(affine).bounds();
            double tolerance = 1e-6 * Math.max(1, Math.max(expected.width(), expected.height()));
            String message = d + " under " + affine + ": " + path.transformed(affine);
            assertWithMessage(message).that(moved.left()).isWithin(tolerance).of(expected.left());
            assertWithMessage(message).that(moved.top()).isWithin(tolerance).of(expected.top());
            assertWithMessage(message).that(moved.right()).isWithin(tolerance).of(expected.right());
            assertWithMessage(message).that(moved.bottom()).isWithin(tolerance).of(expected.bottom());
        }
        assertThat(checked).isGreaterThan(2000);
    }

    @Test
    void appendJoinsAndFixesARelativeStart() {
        Path line = Path.of("M0 0 h10");
        Path next = Path.of("m20 5 l1 1 z");
        assertThat(line.append(next).append(new Path()).toString()).isEqualTo("M0 0 h10 M20 5 l1 1 z");
        assertThat(next.toString()).isEqualTo("m20 5 l1 1 z");
    }

    private static int n(Random random) {
        return random.nextInt(201) - 100;
    }

    private static double r(Random random) {
        return random.nextInt(41) / 10.0 - 2;
    }
}
