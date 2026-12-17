package com.calpano.vectorshapes;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.value.SvgColor;
import com.calpano.vectorshapes.api.Shape;
import com.calpano.vectorshapes.element.SvgShapes;
import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.api.PathCommand;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgCharacters;
import com.calpano.vectorshapes.element.SvgCircle;
import com.calpano.vectorshapes.element.SvgClipPath;
import com.calpano.vectorshapes.element.SvgFeComposite;
import com.calpano.vectorshapes.element.SvgFeConvolveMatrix;
import com.calpano.vectorshapes.element.SvgFeGaussianBlur;
import com.calpano.vectorshapes.element.SvgFilter;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgLinearGradient;
import com.calpano.vectorshapes.element.SvgMarker;
import com.calpano.vectorshapes.element.SvgMask;
import com.calpano.vectorshapes.element.SvgPath;
import com.calpano.vectorshapes.element.SvgPattern;
import com.calpano.vectorshapes.element.SvgPolygon;
import com.calpano.vectorshapes.element.SvgRadialGradient;
import com.calpano.vectorshapes.element.SvgRect;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.element.SvgStop;
import com.calpano.vectorshapes.element.SvgText;
import com.calpano.vectorshapes.element.SvgTspan;
import com.calpano.vectorshapes.value.Keywords.FilterInput;
import com.calpano.vectorshapes.value.Keywords.FontWeight;
import com.calpano.vectorshapes.value.Keywords.LengthAdjust;
import com.calpano.vectorshapes.value.Keywords.SpreadMethod;
import com.calpano.vectorshapes.value.Keywords.TextDecoration;
import com.calpano.vectorshapes.value.Keywords.Units;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgOrient;
import com.calpano.vectorshapes.value.SvgPoint;
import com.calpano.vectorshapes.value.SvgTransform;
import com.calpano.vectorshapes.value.SvgViewBox;
import com.calpano.vectorshapes.write.SvgWriter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Building a drawing and changing it afterwards. */
class SvgModelTest {

    private static final SvgWriter WRITER = SvgWriter.COMPACT.withNamespaces(false);

    @Test
    void addReturnsTheChildAndTheConsumerSeesItAttached() {
        SvgRoot svg = new SvgRoot(100, 100);
        SvgG group = svg.addG(g -> {
            assertThat(g.parent()).isSameInstanceAs(svg);
            g.addRect(1, 2, 3, 4);
        });
        assertThat(svg.childElements()).containsExactly(group);
        assertThat(group.childElements()).hasSize(1);
    }

    @Test
    void gettersAnswerWithLacunaValuesOrNull() {
        assertThat(new SvgRect().width()).isEqualTo(0.0);
        assertThat(new SvgRect().rx()).isNull();
        assertThat(new SvgLinearGradient().x2()).isEqualTo(1.0);
        assertThat(new SvgRect().has(SvgAttributes.WIDTH)).isFalse();
    }

    @Test
    void nullAndUnsetRemove() {
        SvgRect rect = new SvgRect().x(1).id("a").attribute("data-k", "v");
        rect.id(null).unset(SvgAttributes.X).attribute("data-k", null);
        assertThat(rect.attributeNames()).isEmpty();
    }

    @Test
    void rawAndInheritHaveTextButNoTypedValue() {
        SvgRect rect = new SvgRect().strokeWidth(2).inherit(SvgAttributes.STROKE_WIDTH);
        assertThat(rect.strokeWidth()).isNull();
        assertThat(rect.attribute("stroke-width")).isEqualTo("inherit");
    }

    @Test
    void addingMovesANodeFromItsOldParent() {
        SvgRoot svg = new SvgRoot();
        SvgG a = svg.addG();
        SvgG b = svg.addG();
        SvgCircle circle = a.addCircle(1, 1, 1);
        b.add(circle);
        assertThat(a.children()).isEmpty();
        assertThat(circle.parent()).isSameInstanceAs(b);
        assertThrows(IllegalArgumentException.class, () -> a.add(svg));
        assertThrows(IllegalArgumentException.class, () -> a.add(a));
        assertThat(svg.childElements()).containsExactly(a, b).inOrder();
    }

    @Test
    void insertReplaceDetachAndClear() {
        SvgG g = new SvgG();
        SvgRect first = g.addRect();
        SvgRect last = g.addRect();
        SvgCircle circle = g.insert(1, new SvgCircle());
        assertThat(g.childElements()).containsExactly(first, circle, last).inOrder();
        g.insert(0, last);
        assertThat(g.childElements()).containsExactly(last, first, circle).inOrder();
        g.insert(3, last);
        assertThat(g.childElements()).containsExactly(first, circle, last).inOrder();
        assertThrows(IndexOutOfBoundsException.class, () -> g.insert(4, new SvgRect()));
        SvgPath path = new SvgPath();
        circle.replaceWith(path);
        assertThat(circle.parent()).isNull();
        assertThat(g.childElements()).containsExactly(first, path, last).inOrder();
        path.replaceWith(first);
        assertThat(g.childElements()).containsExactly(first, last).inOrder();
        last.detach();
        last.detach();
        assertThat(g.childElements()).containsExactly(first);
        g.clear();
        assertThat(first.parent()).isNull();
        assertThrows(IllegalStateException.class, () -> first.replaceWith(last));
    }

    @Test
    void findsByIdAndByPredicate() {
        SvgRoot svg = new SvgRoot();
        SvgRect deep = svg.addG().addG().addRect().id("deep");
        svg.addCircle().xmlId("c");
        assertThat(svg.findById("deep")).isSameInstanceAs(deep);
        assertThat(svg.findById("c").tag()).isEqualTo("circle");
        assertThat(svg.findById("no")).isNull();
        assertThat(svg.find(e -> e.tag().equals("g"))).hasSize(2);
        svg.find(e -> e.tag().equals("g")).forEach(g -> g.detach());
        assertThat(svg.childElements()).hasSize(1);
    }

    @Test
    void copyIsDeepAndIndependent() {
        SvgRoot svg = new SvgRoot(10, 10);
        SvgPath path = svg.addPath(p -> p.d(d -> d.moveTo(0, 0)).transform(t -> t.rotate(1)));
        svg.addText(1, 2, "hi");
        String before = svg.toSvg();
        SvgRoot copy = svg.copy();
        assertThat(copy.toSvg()).isEqualTo(before);
        SvgPath copied = (SvgPath) copy.childElements().get(0);
        copied.d(d -> d.lineTo(1, 1)).transform(t -> t.scale(2));
        ((SvgCharacters) copy.childElements().get(1).children().get(0)).characters("changed");
        assertThat(svg.toSvg()).isEqualTo(before);
        assertThat(path.copy().parent()).isNull();
    }

    @Test
    void pathsPointsAndTransformsAreEditable() {
        Path d = new Path().moveTo(0, 0).lineBy(1, 2).close();
        d.commands().remove(1);
        assertThat(new SvgPath().d(d).attribute("d")).isEqualTo("M0 0 Z");

        SvgPolygon polygon = new SvgG().addPolygon(0, 0, 10, 0, 10, 10);
        polygon.points().list().set(1, new SvgPoint(5, 5));
        assertThat(polygon.attribute("points")).isEqualTo("0,0 5,5 10,10");
        polygon.points(p -> p.add(1, 1));
        assertThat(polygon.attribute("points")).isEqualTo("0,0 5,5 10,10 1,1");

        SvgG g = new SvgG().transform(t -> t.translate(1, 2)).transform(t -> t.rotate(45, 1, 1));
        assertThat(g.attribute("transform")).isEqualTo("translate(1,2) rotate(45,1,1)");
        assertThat(g.transform(new SvgTransform()).attribute("transform")).isEqualTo("none");
        assertThat(g.transform(new SvgTransform().refSvg(1, 2)).attribute("transform")).isEqualTo("ref(svg,1,2)");
    }

    @Test
    void refusesWhatSvgCannotSay() {
        assertThrows(IllegalArgumentException.class, () -> new SvgRect().x(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new SvgRect().strokeDasharray(1, Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new Path().moveTo(0, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new SvgRect().fill("no-color"));
        assertThrows(IllegalArgumentException.class, () -> SvgColor.of("rgba(0, 50%, 0, 0.5)"));
        for (String bad : new String[] {"", "mm", "1 mm", "1MM", "1.2.3", "1e", "--1", ".", "Infinity", "1d", "0x10"}) {
            assertThrows(IllegalArgumentException.class, () -> SvgLength.parse(bad), bad);
        }
        for (String bad : new String[] {"0 0 1", "0 0 1 2 3", "0,,0 1 2", ",0 0 1 2", "0 0 1 2,", "0 0 1 x"}) {
            assertThrows(IllegalArgumentException.class, () -> SvgViewBox.parse(bad), bad);
        }
        assertThat(SvgColor.of("rgb(0 50% 0)")).isEqualTo(SvgColor.GREEN);
        assertThrows(IllegalArgumentException.class, () -> new SvgG().addPolygon(1, 2, 3));
        assertThrows(IllegalStateException.class, () -> new SvgRect().fill(new SvgLinearGradient()));
        assertThrows(IllegalStateException.class, () -> new SvgG().addUse(new SvgRect()));
    }

    @Test
    void arcs() {
        Path d = new Path().moveTo(0, 0).arcTo(5, 4.5, 30, true, false, 10, 0).arcBy(1, 1, 0, false, true, 2, 2);
        assertThat(new SvgPath().d(d).attribute("d")).isEqualTo("M0 0 A5 4.5 30 1 0 10 0 a1 1 0 0 1 2 2");
        assertThrows(IllegalArgumentException.class, () -> new PathCommand(PathCommand.Type.ARC, false,
                List.of(1.0, 1.0, 0.0, 2.0, 0.0, 1.0, 1.0)));
    }

    @Test
    void opacityOfGroups() {
        assertThat(new SvgG().opacity(0.5).opacity()).isEqualTo(0.5);
    }

    @Test
    void gradientsBuildOnEachOther() {
        SvgLinearGradient base = new SvgLinearGradient().id("base").spreadMethod(SpreadMethod.REFLECT);
        SvgRadialGradient radial = new SvgRadialGradient().href(base).fx(0.3).fy(0.4).fr(0.1)
                .gradientTransform(t -> t.rotate(10)).gradientTransform(t -> t.scale(2));
        assertThat(SvgWriter.COMPACT.withNamespaces(false).write(radial)).isEqualTo("<radialGradient"
                + " xlink:href=\"#base\" fx=\"0.3\" fy=\"0.4\" fr=\"0.1\""
                + " gradientTransform=\"rotate(10) scale(2)\"/>");
        assertThat(base.attribute("spreadMethod")).isEqualTo("reflect");
    }

    @Test
    void effectsReferById() {
        SvgRoot svg = new SvgRoot();
        SvgClipPath clip = svg.addClipPath(c -> c.id("clip").clipPathUnits(Units.OBJECT_BOUNDING_BOX).addCircle(0.5, 0.5, 0.5));
        SvgMask mask = svg.addMask(m -> m.id("mask").addRect(0, 0, 5, 5).fill("white"));
        SvgFilter filter = svg.addFilter(f -> f.id("filter").addFeGaussianBlur(2));
        SvgPattern pattern = svg.addPattern().id("pattern").width(4).height(4).patternUnits(Units.USER_SPACE_ON_USE);
        SvgRect rect = svg.addRect().clipPath(clip).mask(mask).filter(filter).fill(pattern);
        assertThat(rect.clipPath()).isEqualTo("url(#clip)");
        assertThat(SvgWriter.COMPACT.withNamespaces(false).write(rect)).isEqualTo("<rect clip-path=\"url(#clip)\""
                + " mask=\"url(#mask)\" filter=\"url(#filter)\" fill=\"url(#pattern)\"/>");
        assertThrows(IllegalStateException.class, () -> rect.mask(new SvgMask()));
    }

    @Test
    void markersTurn() {
        SvgMarker arrow = new SvgMarker().id("arrow").orient(SvgOrient.AUTO_START_REVERSE).ref(5, 2.5);
        SvgPath path = new SvgPath().markerStart(arrow).markerEnd(arrow);
        assertThat(path.attribute("marker-end")).isEqualTo("url(#arrow)");
        assertThat(arrow.attribute("orient")).isEqualTo("auto-start-reverse");
        assertThat(arrow.orient(SvgOrient.degrees(45)).attribute("orient")).isEqualTo("45");
        assertThat(arrow.refY()).isEqualTo(2.5);
        assertThat(arrow.markerWidth()).isEqualTo(3.0);
    }

    @Test
    void filterStepsUseEachOther() {
        SvgFilter filter = new SvgFilter();
        SvgFeGaussianBlur blur = filter.addFeGaussianBlur().in(FilterInput.SOURCE_ALPHA).stdDeviation(2, 0.5);
        assertThrows(IllegalStateException.class, () -> filter.addFeComposite().in(blur));
        blur.result("blur");
        SvgFeComposite composite = filter.addFeComposite().in(blur).in2(FilterInput.SOURCE_GRAPHIC).arithmetic(0, 1, 0.5, 0);
        assertThat(SvgWriter.COMPACT.withNamespaces(false).write(blur))
                .isEqualTo("<feGaussianBlur in=\"SourceAlpha\" stdDeviation=\"2 0.5\" result=\"blur\"/>");
        assertThat(composite.attribute("in")).isEqualTo("blur");
        assertThat(composite.attribute("operator")).isEqualTo("arithmetic");
        assertThat(new SvgFeConvolveMatrix().order(3).targetX(1).attribute("order")).isEqualTo("3");
    }

    @Test
    void charactersReplaceAndRead() {
        SvgG g = new SvgG();
        var text = g.addText(0, 0, "Hello ");
        text.addTspan("big").fontWeight(FontWeight.BOLD);
        text.addCharacters(" world");
        assertThat(text.characters()).isEqualTo("Hello big world");
        text.characters("new");
        assertThat(text.children()).hasSize(1);
    }

    @Test
    void lengthsKeepTheirUnit() {
        SvgRect rect = new SvgRect().width(SvgLength.percent(50)).height(SvgLength.mm(25.4)).x(SvgLength.px(3)).y(4);
        assertThat(WRITER.write(rect)).isEqualTo("<rect width=\"50%\" height=\"25.4mm\" x=\"3px\" y=\"4\"/>");
        assertThat(rect.x()).isEqualTo(3.0);
        assertThat(rect.height()).isWithin(1e-9).of(96);
        assertThat(rect.get(SvgAttributes.WIDTH)).isNull();
        assertThat(rect.length(SvgAttributes.WIDTH)).isEqualTo(SvgLength.percent(50));
        assertThat(rect.length(SvgAttributes.Y)).isEqualTo(SvgLength.user(4));
        assertThat(rect.length(SvgAttributes.RX)).isNull();
        assertThat(rect.copy().attribute("width")).isEqualTo("50%");
        assertThat(rect.width(7).attribute("width")).isEqualTo("7");
        assertThat(rect.width((SvgLength) null).has(SvgAttributes.WIDTH)).isFalse();
        assertThat(new SvgText().fontSize(SvgLength.em(1.5)).attribute("font-size")).isEqualTo("1.5em");
        assertThat(new SvgStop().offset(SvgLength.percent(25)).offset()).isEqualTo(0.25);
        assertThrows(IllegalArgumentException.class, () -> rect.length(SvgAttributes.OPACITY, SvgLength.percent(50)));
        assertThat(SvgLength.in(1).userUnits()).isEqualTo(96.0);
        assertThat(SvgLength.pc(2).userUnits()).isEqualTo(32.0);
        assertThat(SvgLength.ex(2).userUnits()).isNull();
        for (SvgLength length : new SvgLength[] {SvgLength.in(8.5), SvgLength.pc(-1), SvgLength.ex(0.5), SvgLength.user(3),
                SvgLength.percent(12.5), SvgLength.mm(1e-3)}) {
            assertThat(SvgLength.parse(length.toSvg(NumberFormat.DEFAULT))).isEqualTo(length);
        }
        assertThat(SvgLength.parse(" +1.5E2pt\n")).isEqualTo(SvgLength.pt(150));
        assertThat(SvgViewBox.parse("0,0\t10.5 , -2e1")).isEqualTo(new SvgViewBox(0, 0, 10.5, -20));
        SvgViewBox box = new SvgViewBox(-1, 2.5, 100, 0.25);
        assertThat(SvgViewBox.parse(box.toSvg(NumberFormat.DEFAULT))).isEqualTo(box);
    }

    @Test
    void textIsFittedAndDecorated() {
        SvgTspan run = new SvgTspan().x(5).dy(0, 1).textLength(42.5).lengthAdjust(LengthAdjust.SPACING_AND_GLYPHS)
                .textDecoration(TextDecoration.UNDERLINE, TextDecoration.LINE_THROUGH);
        assertThat(WRITER.write(run)).isEqualTo("<tspan x=\"5\" dy=\"0,1\" textLength=\"42.5\""
                + " lengthAdjust=\"spacingAndGlyphs\" text-decoration=\"underline line-through\"/>");
        assertThat(run.textDecoration()).containsExactly(TextDecoration.UNDERLINE, TextDecoration.LINE_THROUGH).inOrder();
        assertThat(run.textLength()).isEqualTo(42.5);
    }

    @Test
    void drawsShapes() {
        Shape shape = new Shape(8, 4, List.of(new Shape.Layer(Path.of("M0 0h8v4z")), new Shape.Layer(Path.of("M1 1h1z"), "warm", 0.5)));
        SvgG group = SvgShapes.add(new SvgRoot(100, 100), shape, 10, 20, 16, 16, name -> SvgColor.ORANGE);
        assertThat(group.attribute("transform")).isEqualTo("translate(10,24) scale(2)");
        SvgPath first = (SvgPath) group.childElements().get(0);
        SvgPath second = (SvgPath) group.childElements().get(1);
        assertThat(first.attribute("fill")).isNull();
        assertThat(second.attribute("fill")).isEqualTo("#ffa500");
        assertThat(second.attribute("fill-opacity")).isEqualTo("0.5");
        first.d().close();
        assertThat(shape.layers().get(0).path().commands()).hasSize(4);
    }

    @Test
    void readsPathData() {
        Map<String, String> written = Map.of(
                "M0 0h8v4z", "M0 0 h8 v4 z",
                " m 1,2 3,4 5,6 Z ", "m1 2 l3 4 l5 6 Z",
                "M1 2 3 4", "M1 2 L3 4",
                "M.5.5-1-2", "M0.5 0.5 L-1 -2",
                "M0 0a1 2 30 0110-5 1 2 30 1 0,3,4", "M0 0 a1 2 30 0 1 10 -5 a1 2 30 1 0 3 4",
                "M1e1-2E-1zm1 1", "M10 -0.2 z m1 1",
                "M0 0C1 2 3 4 5 6S1 2 3 4Q1 2 3 4T5 6", "M0 0 C1 2 3 4 5 6 S1 2 3 4 Q1 2 3 4 T5 6",
                "", "");
        written.forEach((text, expected) -> assertThat(new SvgPath().d(text).attribute("d")).isEqualTo(expected));
        assertThat(new SvgG().addPath("M0 0h8").d().commands()).hasSize(2);
        for (String bad : List.of("L1 2", "M", "M1", "M1 2 3", "M1,,2", "M1 2,", "M0 0 X", "M0 0a1 1 0 2 0 1 1", "none",
                "M0 0z1", "M1e30 0", "M0 0 L NaN 1", "Mé")) {
            assertThrows(IllegalArgumentException.class, () -> Path.of(bad), bad);
        }
    }
}
