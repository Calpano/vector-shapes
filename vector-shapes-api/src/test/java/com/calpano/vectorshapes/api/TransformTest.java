package com.calpano.vectorshapes.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransformTest {

    @Test
    void stepsAsAMatrix() {
        Transform t = Transform.NONE.translate(10, 20).rotate(90).scale(2);
        assertThat(t.toString()).isEqualTo("translate(10,20) rotate(90) scale(2)");
        Point p = new Point(3, 0).through(t.affine());
        assertThat(p.distance(new Point(10, 26))).isLessThan(1e-12);
        assertThat(new Point(5, 5).through(Transform.NONE.rotate(77, 5, 5).affine()).distance(new Point(5, 5))).isLessThan(1e-12);
        assertThat(Transform.NONE.affine()).isEqualTo(Affine.IDENTITY);
        assertThat(Transform.NONE.toString()).isEqualTo("none");
        assertThat(Transform.NONE.translate(10, 20).times(Transform.NONE.rotate(90).scale(2))).isEqualTo(t);
        assertThat(t.times(Transform.NONE)).isSameInstanceAs(t);
    }

    @Test
    void refusesWrongArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Transform.Step(Transform.Type.ROTATE, List.of(1.0, 2.0)));
        assertThrows(IllegalArgumentException.class, () -> new Transform.Step(Transform.Type.TRANSLATE, List.of()));
        assertThrows(IllegalArgumentException.class, () -> Transform.NONE.scale(Double.NaN));
    }

    @Test
    void rotatesTheShortWay() {
        assertThat(Transform.NONE.rotate(350).mix(Transform.NONE.rotate(20), 0.5)).isEqualTo(Transform.NONE.rotate(365));
        assertThat(Transform.NONE.rotate(20).mix(Transform.NONE.rotate(350), 0.5)).isEqualTo(Transform.NONE.rotate(5));
    }

    @Test
    void differentKindsAreMixedAsMatrices() {
        Transform a = Transform.NONE.translate(10, 0);
        Transform b = Transform.NONE.scale(3);
        assertThat(a.mix(b, 0.5).affine()).isEqualTo(new Affine(2, 0, 0, 2, 5, 0));
        assertThat(a.mix(b, 0)).isSameInstanceAs(a);
        assertThat(a.mix(b, 1)).isSameInstanceAs(b);
    }

    @Test
    void translationsAreJoined() {
        Transform mixed = Transform.NONE.translate(10, 0).translate(0, 10).rotate(10)
                .mix(Transform.NONE.translate(20, 20).rotate(30), 0.5);
        assertThat(mixed).isEqualTo(Transform.NONE.translate(15, 15).rotate(20));
        assertThat(Transform.NONE.mix(Transform.NONE.translate(8, 4), 0.25)).isEqualTo(Transform.NONE.translate(2, 1));
        assertThat(Transform.NONE.translate(8, 4).mix(Transform.NONE, 0.25)).isEqualTo(Transform.NONE.translate(6, 3));
    }

    @Test
    void whatIsEqualStaysTheSameInstance() {
        Transform a = Transform.NONE.translate(1, 2);
        assertThat(a.mix(Transform.NONE.translate(1, 2), 0.5)).isSameInstanceAs(a);
    }

    @Test
    void pointsGoThroughAndBack() {
        Affine m = Affine.translate(5, 6).times(Affine.rotate(30)).times(Affine.scale(2, 3));
        assertThat(new Point(7, 8).through(m).backThrough(m).distance(new Point(7, 8))).isLessThan(1e-12);
        assertThat(new Point(7, 8).backThrough(Affine.scale(0, 1))).isEqualTo(Point.ZERO);
        assertThat(new Point(3, 4).length()).isEqualTo(5);
    }
}
