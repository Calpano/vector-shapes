package com.calpano.vectorshapes;

import com.calpano.vectorshapes.api.Affine;
import com.calpano.vectorshapes.api.Bounds;
import com.calpano.vectorshapes.api.Point;
import com.calpano.vectorshapes.api.Transform;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.layers.BoxContent;
import com.calpano.vectorshapes.layers.Emerge;
import com.calpano.vectorshapes.layers.Layer;
import com.calpano.vectorshapes.layers.LayeredView;
import com.calpano.vectorshapes.layers.ViewMixer;
import com.calpano.vectorshapes.measure.SvgBounds;
import com.calpano.vectorshapes.mix.SvgLayers;
import com.calpano.vectorshapes.read.SvgParser;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgTransform;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SvgLayersTest {

    private static LayeredView view(Consumer<SvgG> content) {
        SvgG g = new SvgG();
        content.accept(g);
        return SvgLayers.of(g);
    }

    private static String mix(Consumer<SvgG> a, Consumer<SvgG> b, double t) {
        return SvgLayers.draw(ViewMixer.mix(view(a), view(b), t)).toSvg().replaceAll("\\s+", " ");
    }

    @Test
    void mixesNumbersAndColors() {
        String mixed = mix(g -> g.addRect(0, 0, 10, 10).fill("black").strokeWidth(1),
                g -> g.addRect(10, 0, 20, 10).fill("#ff0080").strokeWidth(2), 0.5);
        assertThat(mixed).contains("x=\"5\"");
        assertThat(mixed).contains("width=\"15\"");
        assertThat(mixed).contains("fill=\"#800040\"");
        assertThat(mixed).contains("stroke-width=\"1.5\"");
    }

    @Test
    void noneIsTransparent() {
        assertThat(mix(g -> g.addRect(0, 0, 1, 1).fill("none"), g -> g.addRect(0, 0, 1, 1).fill("red"), 0.25))
                .contains("rgba(255");
    }

    @Test
    void whatCannotBeMixedComesFromTheBase() {
        assertThat(mix(g -> g.addText(0, 0, "a").fill("url(#x)"), g -> g.addText(0, 0, "b").fill("red"), 0.9))
                .contains("fill=\"url(#x)\"");
        assertThat(mix(g -> g.addText(0, 0, "a"), g -> g.addText(0, 0, "b"), 0.9)).contains("a</text>");
        assertThat(mix(g -> g.addRect(0, 0, 1, 1), g -> g.addCircle(0, 0, 1), 0.9)).contains("<rect");
        assertThat(mix(g -> g.addPath("M0 0H9"), g -> g.addPath("M0 0V9"), 0.9)).contains("H9");
    }

    @Test
    void mixesPathsPointsAndTransformsInside() {
        assertThat(mix(g -> g.addPath("M0 0L10 0z"), g -> g.addPath("M0 10L20 0z"), 0.5)).contains("M0 5");
        assertThat(mix(g -> g.addPolygon(0, 0, 10, 0, 0, 10), g -> g.addPolygon(0, 0, 20, 0, 0, 10), 0.5)).contains("15");
        assertThat(mix(g -> g.addG(i -> i.transform(t -> t.rotate(10))), g -> g.addG(i -> i.transform(t -> t.rotate(30))), 0.5))
                .contains("rotate(20)");
        assertThat(mix(g -> g.addG(i -> i.transform(t -> t.refSvg(1, 2))), g -> g.addG(), 0.5)).contains("ref(svg,1,2)");
    }

    @Test
    void fadesWhatIsOnlyInOne() {
        LayeredView with = view(g -> g.addG(e -> e.id("x").opacity(0.5)));
        LayeredView without = view(g -> { });
        assertThat(SvgLayers.element(ViewMixer.mix(with, without, 0.5).layer("x")).attribute("opacity")).isEqualTo("0.25");
        assertThat(ViewMixer.mix(with, without, 1).layer("x")).isNull();
        assertThat(mix(g -> { }, g -> g.addRect(0, 0, 1, 1), 0.5)).contains("opacity=\"0.5\"");
    }

    @Test
    void sameIdIsTheSameElsewhereInTheTree() {
        LayeredView inside = view(g -> g.addG(o -> o.id("o").opacity(0.5).transform(t -> t.translate(100, 0)))
                .addG().opacity(0.5).addG(e -> e.id("x").transform(t -> t.translate(0, 20))));
        LayeredView outside = view(g -> g.addG(e -> e.id("x")));
        Layer mixed = ViewMixer.mix(outside, inside, 0.5).layer("x");
        assertThat(Point.ZERO.through(mixed.affine())).isEqualTo(new Point(50, 10));
        assertThat(mixed.opacity()).isEqualTo(0.625);
        assertThat(inside.isWithin("x", "o")).isTrue();
        assertThat(inside.layer("o").parentId()).isNull();
        assertThat(inside.without("o").ids()).containsExactly(SvgLayers.REST);
    }

    @Test
    void zIndexesAndEmerges() {
        SvgG g = new SvgG();
        g.addG(e -> e.id("a"));
        g.addG(e -> e.id("b")).addG(e -> e.id("c"));
        LayeredView view = SvgLayers.of(g, Map.of("a", 1), Map.of("c", new Emerge("a", true)));
        assertThat(view.paintOrder()).containsExactly(SvgLayers.REST, "b", "c", "a").inOrder();
        assertThat(view.layer("c").stacking()).containsExactly(0, 0);
        assertThat(view.layer("c").emerge()).isEqualTo(new Emerge("a", true));
    }

    @Test
    void apartAndTogetherAgain() {
        SvgG g = new SvgG();
        g.addRect(0, 0, 5, 5);
        SvgG house = g.addG(e -> e.id("house").opacity(0.5).transform(t -> t.translate(5, 0).rotate(90)));
        house.addRect(0, 0, 10, 20).fill("red");
        Bounds before = SvgBounds.DEFAULT.below(house);
        LayeredView view = SvgLayers.of(g);
        assertThat(view.bounds("house")).isEqualTo(before);
        assertThat(house.id()).isNull();
        assertThat(house.transform()).isNull();
        String drawn = SvgLayers.draw(view).toSvg();
        assertThat(drawn).contains("id=\"house\"");
        assertThat(drawn).contains("transform=\"translate(5,0) rotate(90)\"");
        assertThat(drawn).contains("opacity=\"0.5\"");
        assertThat(SvgLayers.draw(view).toSvg()).isEqualTo(drawn);
        assertThat(SvgLayers.draw(view.renamed("copy-")).toSvg()).contains("id=\"copy-house\"");
    }

    /** Of a turned circle, and not that of its box. */
    @Test
    void boundsAreExact() {
        LayeredView view = view(g -> g.addCircle(0, 0, 10).id("c").transform(t -> t.rotate(45)));
        assertThat(view.bounds("c").width()).isWithin(1e-9).of(20);
    }

    @Test
    void valuesKeptAsText() {
        SvgRoot svg = SvgParser.DEFAULT.withTypedValues(false).parse("<svg xmlns=\"http://www.w3.org/2000/svg\">"
                + "<g id=\"a\" transform=\"translate(3 4)\" opacity=\"50%\"/><g id=\"b\" transform=\"none\" opacity=\"0.25\"/></svg>");
        LayeredView view = SvgLayers.of(svg);
        assertThat(view.layer("a").transform()).isEqualTo(Transform.NONE.translate(3, 4));
        assertThat(view.layer("a").opacity()).isEqualTo(0.5);
        assertThat(view.layer("b").transform().isNone()).isTrue();
        assertThat(view.layer("b").opacity()).isEqualTo(0.25);
    }

    @Test
    void idsAreUniqueButNotInDefs() {
        assertThrows(IllegalArgumentException.class, () -> view(g -> {
            g.addG(e -> e.id("x"));
            g.addG(e -> e.id("x"));
        }));
        assertThat(view(g -> g.addDefs(d -> d.addG(e -> e.id("x")))).ids()).containsExactly(SvgLayers.REST);
    }

    @Test
    void drawsOnlySvg() {
        LayeredView boxes = LayeredView.of(List.of(new Layer("x", Transform.NONE, new BoxContent(1, 1, null))));
        assertThrows(IllegalArgumentException.class, () -> SvgLayers.draw(boxes));
        LayeredView svg = view(g -> g.addG(e -> e.id("x")));
        assertThat(ViewMixer.mix(svg, boxes, 0.9).layer("x").content()).isSameInstanceAs(svg.layer("x").content());
    }

    @Test
    void transformsBothWays() {
        String text = "matrix(1,2,3,4,5,6) translate(1) scale(2,3) rotate(10,1,2) skewX(5) skewY(6)";
        SvgTransform svg = SvgTransform.parse(text);
        assertThat(svg.toTransform().toString()).isEqualTo(text);
        assertThat(SvgTransform.of(svg.toTransform()).steps()).isEqualTo(svg.steps());
        assertThat(new SvgTransform().refSvg(1, 2).toTransform().isNone()).isTrue();
        assertThat(new SvgTransform().refSvg(1, 2).affine()).isEqualTo(Affine.IDENTITY);
    }

    /** Parts of a text with ids are no layers, else they would be gone from the text. */
    @Test
    void textStaysTogether() {
        Consumer<SvgG> content = g -> g.addText(t -> {
            t.id("label").addTextPath("#ring", "a").id("part").startOffset(SvgLength.percent(20));
            t.addTspan("b").id("run");
        });
        assertThat(view(content).ids()).containsExactly(SvgLayers.REST, "label");
        String mixed = mix(content, g -> g.addText(t -> {
            t.id("label").addTextPath("#other", "c").id("part").startOffset(SvgLength.percent(40));
            t.addTspan("d").id("run");
        }), 0.5);
        assertThat(mixed).contains("<text id=\"label\"><textPath xlink:href=\"#ring\" id=\"part\" startOffset=\"30%\">a</textPath>"
                + "<tspan id=\"run\">b</tspan></text>");
    }
}
