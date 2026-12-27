package com.calpano.vectorshapes;

import com.calpano.vectorshapes.api.Triangulation;
import com.calpano.vectorshapes.element.SvgClipPath;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgFilter;
import com.calpano.vectorshapes.element.SvgLinearGradient;
import com.calpano.vectorshapes.element.SvgMarker;
import com.calpano.vectorshapes.element.SvgMask;
import com.calpano.vectorshapes.element.SvgPath;
import com.calpano.vectorshapes.element.SvgPattern;
import com.calpano.vectorshapes.element.SvgRadialGradient;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.layers.LayeredView;
import com.calpano.vectorshapes.layers.ViewMixer;
import com.calpano.vectorshapes.mix.SvgLayers;
import com.calpano.vectorshapes.read.SvgParser;
import com.calpano.vectorshapes.spec.SvgProblem;
import com.calpano.vectorshapes.spec.SvgValidator;
import com.calpano.vectorshapes.value.Keywords.LineJoin;
import com.calpano.vectorshapes.value.Keywords.TextAnchor;
import com.calpano.vectorshapes.value.Keywords.Units;
import com.calpano.vectorshapes.value.SvgColor;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgOrient;
import com.calpano.vectorshapes.write.SvgWriter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The examples of README.adoc. */
class ReadmeTest {

    @Test
    void example() throws Exception {
        SvgRoot svg = new SvgRoot(200, 100);
        SvgLinearGradient sky = svg.addLinearGradient(g -> {
            g.id("sky").addStop(0, "white");
            g.addStop(1, "#48f");
        });
        svg.addRect(0, 0, 200, 100).fill(sky);
        svg.addG(g -> {
            g.id("house").stroke("black").strokeLinejoin(LineJoin.ROUND);
            g.addRect(60, 50, 50, 40).fill("silver");
            g.addPath(p -> p.d(d -> d.moveTo(55, 50).lineTo(85, 25).lineTo(115, 50).close()));
        });

        SvgElement<?> house = svg.findById("house");
        svg.addUse(house).x(60);
        house.attribute("data-key", "42");

        String pretty = svg.toSvg();
        String small = SvgWriter.COMPACT.withDecimals(2).write(svg);
        List<SvgProblem> problems = SvgValidator.validate(svg);

        assertThat(problems).isEmpty();
        assertThat(small.length()).isLessThan(pretty.length());
        house.attribute("data-key", null);
        assertThat(Schema.tiny12().validate(svg.toSvg())).isEmpty();
    }

    @Test
    void beyondSvgTiny() throws Exception {
        SvgRoot svg = new SvgRoot(100, 100);
        SvgRadialGradient ball = svg.addRadialGradient(g -> g.id("ball").fx(0.3).fy(0.3).addStop(0, "white"));
        ball.addStop(1, SvgColor.DEEPPINK.withAlpha(0.8));
        svg.addG(g -> {
            g.opacity(0.6);
            g.addCircle(30, 30, 20).fill(ball);
            g.addPath(p -> p.fill("orange")
                    .d(d -> d.moveTo(60, 60).lineBy(30, 0).arcBy(30, 30, 0, true, true, -30, -30).close()));
        });

        assertThat(SvgValidator.validate(svg)).isEmpty();
        assertThat(SvgValidator.validate(svg.tiny())).isNotEmpty();
    }

    @Test
    void effects() throws Exception {
        SvgRoot svg = new SvgRoot(200, 100);
        SvgPattern checks = svg.addPattern(p -> {
            p.id("checks").width(10).height(10).patternUnits(Units.USER_SPACE_ON_USE);
            p.addRect(0, 0, 5, 5).fill("steelblue");
            p.addRect(5, 5, 5, 5).fill("steelblue");
        });
        SvgClipPath circle = svg.addClipPath(c -> c.id("circle").addCircle(50, 50, 40));
        SvgLinearGradient fade = svg.addLinearGradient(g -> g.id("fade").addStop(0, "white"));
        fade.addStop(1, "black");
        SvgMask fadeOut = svg.addMask(m -> m.id("fadeOut").addRect(0, 0, 100, 100).fill(fade));
        SvgMarker arrow = svg.addMarker(m -> {
            m.id("arrow").viewBox(0, 0, 10, 10).ref(8, 5).size(6, 6).orient(SvgOrient.AUTO_START_REVERSE);
            m.addPolygon(0, 0, 10, 5, 0, 10);
        });
        SvgFilter shadow = svg.addFilter(f -> f.id("shadow").addFeDropShadow(2, 2, 1.5).floodOpacity(0.5));

        svg.addG(g -> g.mask(fadeOut).addRect(0, 0, 100, 100).fill(checks).clipPath(circle));
        svg.addLine(110, 80, 190, 80).stroke("black").strokeWidth(2).markerStart(arrow).markerEnd(arrow);
        svg.addRect(120, 20, 60, 40).fill("gold").filter(shadow);

        assertThat(SvgValidator.validate(svg)).isEmpty();
        shadow.clear();
        assertThat(Schema.svg11().validate(svg.toSvg())).isEmpty();
    }

    @Test
    void layers() {
        SvgRoot before = new SvgRoot(200, 100);
        before.addG(g -> g.id("card").transform(t -> t.rotate(350))).addRect(0, 0, 40, 60).fill("black");
        SvgRoot after = new SvgRoot(200, 100);
        after.addG(g -> g.id("card").transform(t -> t.rotate(20))).addRect(0, 0, 80, 60).fill("white");

        LayeredView mixed = ViewMixer.mix(SvgLayers.of(before), SvgLayers.of(after), 0.5);
        String svg = SvgLayers.draw(mixed).toSvg();

        assertThat(svg).contains("rotate(365)");
        assertThat(svg).contains("width=\"60\"");
        assertThat(svg).contains("fill=\"#808080\"");
    }

    @Test
    void textPath() {
        SvgRoot svg = new SvgRoot(100, 100);
        SvgPath ring = svg.addDefs().addPath("M10 50A40 40 0 0 1 90 50").id("ring");
        svg.addText().addTextPath(ring, "Hello").startOffset(SvgLength.percent(50)).textAnchor(TextAnchor.MIDDLE);

        assertThat(SvgValidator.validate(svg)).isEmpty();
        assertThat(svg.toSvg()).contains("startOffset=\"50%\"");
    }

    @Test
    void triangulation() {
        Triangulation triangulation = Triangulation.of(0, 0, 100, 0, 0, 100);
        Triangulation.Projection at = triangulation.project(25, -10);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < at.count(); i++) {
            b.append(at.point(i) + " counts " + at.weight(i)).append(", ");
        }

        assertThat(b.toString()).isEqualTo("0 counts 0.75, 1 counts 0.25, ");
        assertThat(at.y()).isEqualTo(0);
    }

    @Test
    void reading() {
        String text = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"5mm\">\n  <rect width=\"inherit\"/>\n</svg>";
        byte[] file = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        SvgRoot read = SvgParser.DEFAULT.parse(file);
        SvgLength width = read.width();
        SvgRoot tidy = SvgParser.DEFAULT.withWhiteSpace(false).parse(text);

        assertThat(width).isEqualTo(SvgLength.mm(5));
        assertThat(read.toSvg()).isEqualTo(text + "\n");
        assertThat(tidy.childElements().get(0).attribute("width")).isEqualTo("inherit");
        assertThat(SvgParser.DEFAULT.withTypedValues(false).parse(text).width()).isNull();
        assertThrows(IllegalArgumentException.class, () -> SvgParser.DEFAULT.parse("<svg><rect></svg"));
    }
}
