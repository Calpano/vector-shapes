package com.calpano.vectorshapes;

import com.calpano.vectorshapes.api.Bounds;
import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.measure.SvgBounds;
import com.calpano.vectorshapes.read.SvgParser;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class SvgBoundsTest {

    private static final String FILE = "<svg xmlns=\"http://www.w3.org/2000/svg\" xmlns:xlink=\"http://www.w3.org/1999/xlink\">"
            + "<defs><rect id=\"hidden\" width=\"1000\" height=\"1000\"/></defs>"
            + "<g id=\"g\" transform=\"translate(100,50)\">"
            + "<rect id=\"rect\" x=\"1\" y=\"2\" width=\"10px\" height=\"20\" stroke=\"black\" stroke-width=\"4\"/>"
            + "<circle id=\"circle\" cx=\"50\" cy=\"50\" r=\"10\"/>"
            + "<ellipse id=\"ellipse\" cx=\"0\" cy=\"0\" rx=\"20\" ry=\"5\" transform=\"rotate(90)\"/>"
            + "<line id=\"line\" x1=\"-5\" y1=\"0\" x2=\"5\" y2=\"3\"/>"
            + "<polygon id=\"polygon\" points=\"0,0 30,0 15,-40\"/>"
            + "<path id=\"path\" d=\"M0 0 C0 100 100 100 100 0 A50 50 0 0 1 200 0\"/>"
            + "<text id=\"text\" x=\"0\" y=\"200\">far away</text>"
            + "<rect id=\"none\" x=\"-500\" width=\"1\" height=\"1\" display=\"none\"/>"
            + "</g>"
            + "<use id=\"use\" xlink:href=\"#circle\" x=\"1000\"/>"
            + "</svg>";

    private static SvgElement<?> element(SvgRoot root, String id) {
        return root.findById(id);
    }

    @Test
    void eachShapeAlone() {
        for (boolean typed : new boolean[] {true, false}) {
            SvgRoot root = SvgParser.DEFAULT.withTypedValues(typed).parse(FILE);
            SvgBounds bounds = SvgBounds.DEFAULT;
            assertThat(bounds.of(element(root, "rect"))).isEqualTo(new Bounds(1, 2, 11, 22));
            assertThat(bounds.of(element(root, "circle"))).isEqualTo(new Bounds(40, 40, 60, 60));
            assertClose(bounds.of(element(root, "ellipse")), new Bounds(-5, -20, 5, 20));
            assertThat(bounds.of(element(root, "line"))).isEqualTo(new Bounds(-5, 0, 5, 3));
            assertThat(bounds.of(element(root, "polygon"))).isEqualTo(new Bounds(0, -40, 30, 0));
            assertClose(bounds.of(element(root, "path")), new Bounds(0, -50, 200, 75));
            assertThat(bounds.of(element(root, "text")).isEmpty()).isTrue();
            assertThat(bounds.of(element(root, "g")).isEmpty()).isTrue();
            assertThat(bounds.of(element(root, "none")).isEmpty()).isTrue();
        }
    }

    @Test
    void optionsAsPlantUmlCounts() {
        SvgRoot root = SvgParser.DEFAULT.parse(FILE);
        SvgBounds plantUml = SvgBounds.DEFAULT.withCurves(Path.Curves.CONTROL_POINTS).withArcs(Path.Arcs.END_POINTS);
        assertThat(plantUml.of(element(root, "path"))).isEqualTo(new Bounds(0, 0, 200, 100));
        assertThat(plantUml.of(element(root, "circle"))).isEqualTo(new Bounds(40, 40, 60, 60));
        assertThat(SvgBounds.DEFAULT.withStroke(true).of(element(root, "rect"))).isEqualTo(new Bounds(-1, 0, 13, 24));
        SvgBounds measured = SvgBounds.DEFAULT.withText(e -> Bounds.of(0, 190, 50, 12));
        assertThat(measured.of(element(root, "text"))).isEqualTo(new Bounds(0, 190, 50, 202));
    }

    /** A use draws its target in its own place: the transforms above the target do not count. */
    @Test
    void belowAppliesTransformsAndFollowsUses() {
        SvgRoot root = SvgParser.DEFAULT.parse(FILE);
        assertClose(SvgBounds.DEFAULT.below(element(root, "g")), new Bounds(95, 0, 300, 125));
        assertThat(SvgBounds.DEFAULT.of(element(root, "use"))).isEqualTo(new Bounds(1040, 40, 1060, 60));
        assertClose(SvgBounds.DEFAULT.below(root), new Bounds(95, 0, 1060, 125));
    }

    private static void assertClose(Bounds actual, Bounds expected) {
        assertThat(actual.left()).isWithin(1e-9).of(expected.left());
        assertThat(actual.top()).isWithin(1e-9).of(expected.top());
        assertThat(actual.right()).isWithin(1e-9).of(expected.right());
        assertThat(actual.bottom()).isWithin(1e-9).of(expected.bottom());
    }
}
