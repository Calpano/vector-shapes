package com.calpano.vectorshapes.j2cl;

import com.calpano.vectorshapes.api.Affine;
import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.api.Transform;
import com.calpano.vectorshapes.api.Triangulation;
import com.calpano.vectorshapes.element.SvgClipPath;
import com.calpano.vectorshapes.element.SvgFeFlood;
import com.calpano.vectorshapes.element.SvgFeOffset;
import com.calpano.vectorshapes.element.SvgFilter;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgLinearGradient;
import com.calpano.vectorshapes.element.SvgMarker;
import com.calpano.vectorshapes.element.SvgMask;
import com.calpano.vectorshapes.element.SvgPath;
import com.calpano.vectorshapes.element.SvgPattern;
import com.calpano.vectorshapes.element.SvgRadialGradient;
import com.calpano.vectorshapes.element.SvgRawXml;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.element.SvgStop;
import com.calpano.vectorshapes.element.SvgText;
import com.calpano.vectorshapes.layers.BoxContent;
import com.calpano.vectorshapes.layers.Emerge;
import com.calpano.vectorshapes.layers.Layer;
import com.calpano.vectorshapes.layers.LayeredView;
import com.calpano.vectorshapes.layers.ViewMixer;
import com.calpano.vectorshapes.measure.SvgBounds;
import com.calpano.vectorshapes.mix.SvgLayers;
import com.calpano.vectorshapes.read.SvgParser;
import com.calpano.vectorshapes.spec.SvgProblem;
import com.calpano.vectorshapes.spec.SvgValidator;
import com.calpano.vectorshapes.value.Keywords.Align;
import com.calpano.vectorshapes.value.Keywords.AnimatedTransform;
import com.calpano.vectorshapes.value.Keywords.ColorInterpolation;
import com.calpano.vectorshapes.value.Keywords.CompositeOperator;
import com.calpano.vectorshapes.value.Keywords.FillRule;
import com.calpano.vectorshapes.value.Keywords.FilterInput;
import com.calpano.vectorshapes.value.Keywords.FontWeight;
import com.calpano.vectorshapes.value.Keywords.LengthAdjust;
import com.calpano.vectorshapes.value.Keywords.LineCap;
import com.calpano.vectorshapes.value.Keywords.LineJoin;
import com.calpano.vectorshapes.value.Keywords.SpreadMethod;
import com.calpano.vectorshapes.value.Keywords.TextAnchor;
import com.calpano.vectorshapes.value.Keywords.TextDecoration;
import com.calpano.vectorshapes.value.Keywords.Units;
import com.calpano.vectorshapes.value.SvgAspectRatio;
import com.calpano.vectorshapes.value.SvgColor;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgOrient;
import com.calpano.vectorshapes.write.SvgWriter;
import jsinterop.annotations.JsType;

import java.util.List;
import java.util.Map;

/** One drawing that uses most of the model, and the corners where Java and JavaScript differ. */
@JsType(namespace = "vectorshapes")
public final class Showcase {

    private Showcase() {
    }

    private static SvgRoot drawing() {
        SvgRoot svg = new SvgRoot(320, 240).preserveAspectRatio(SvgAspectRatio.of(Align.X_MID_Y_MID));
        svg.addTitle("Landscape & <friends>");
        svg.addMetadata().add(new SvgRawXml("<x:made xmlns:x=\"urn:x\" by=\"vector-shapes\"/>"));
        SvgLinearGradient sky = svg.addLinearGradient(g -> g.id("sky").x2(0).y2(1).addStop(0, "#48f"));
        sky.addStop(1, SvgColor.WHITE);
        SvgRadialGradient sun = svg.addRadialGradient(g -> g.id("sun").addStop(0, "yellow"));
        sun.addStop(1, "rgb(100%, 50%, 0%)").stopOpacity(0.75);

        svg.addRect(0, 0, 320, 240).fill(sky);
        svg.addCircle(250, 60, 30).fill(sun).addAnimateMotion(a -> a.path(
                new Path().moveTo(0, 0).quadraticBy(-100, -40, -200, 0))
                .dur(4).repeatCount("indefinite"));
        svg.addPath(p -> p.id("hill").d(d -> d.moveTo(0, 200).cubicTo(60, 120, 100, 120, 160, 190)
                        .smoothCubicTo(260, 130, 320, 180).verticalTo(240).horizontalTo(0).close())
                .fill("green").fillRule(FillRule.EVENODD));
        SvgG house = svg.addG(g -> {
            g.id("house").stroke("black").strokeWidth(1.5).strokeLinejoin(LineJoin.ROUND);
            g.addRect(60, 150, 50, 40).fill("silver").rx(2);
            g.addPolygon(55, 150, 85, 125, 115, 150).fill("maroon");
            g.addLine(85, 190, 85, 170).strokeLinecap(LineCap.SQUARE).strokeDasharray(3, 1.5);
        });
        svg.addUse(house).x(120).transform(t -> t.translate(40, 30).scale(0.8).rotate(1.0 / 3));
        svg.addEllipse(200, 215, 30, 8).fill("teal").fillOpacity(0.1 + 0.2).addAnimateTransform(
                a -> a.attributeName("transform").type(AnimatedTransform.SCALE).values("1", "1.1", "1").dur("2s"));
        svg.addG(g -> {
            g.opacity(0.6);
            g.addPath(p -> p.fill("orange").stroke("DarkOrange").d(d -> d.moveTo(60, 60).lineBy(30, 0)
                    .arcBy(30, 30, 0, true, true, -30, -30).close()));
            g.addPath(p -> p.fill("none").stroke("rgb(148 0 211 / 50%)").strokeWidth(5).d(d -> d.moveTo(120, 80)
                    .arcTo(30, 15, -20, false, true, 180, 80).arcTo(30, 15, -20, false, false, 210, 60)));
        });
        svg.addRadialGradient(g -> g.id("ball").fx(0.3).fy(0.3).addStop(0, "hsl(330, 100%, 90%)"))
                .addStop(1, SvgColor.DEEPPINK.withAlpha(0.8));
        svg.addCircle(130, 110, 16).fill("url(#ball)");
        svg.addLinearGradient(g -> g.id("stripes").x2(0.1).spreadMethod(SpreadMethod.REFLECT)
                .gradientTransform(t -> t.rotate(30)).addStop(0, "crimson")).addStop(1, "gold");
        SvgLinearGradient steep = svg.addLinearGradient().id("steep");
        steep.href("#stripes").gradientTransform(t -> t.rotate(80));
        svg.addRect(270, 200, 40, 30).fill("url(#stripes)");
        svg.addRect(225, 200, 40, 30).fill(steep);
        svg.addText(160, 30, "Grüße 🌞 ").textAnchor(TextAnchor.MIDDLE).fontSize(18)
                .fontFamily("'DejaVu Sans', sans-serif").addTspan("vector").fontWeight(FontWeight.BOLD);
        svg.addPath("M280 10h8v4zm12 0a4 4 0 118 0 4 4 0 01-8 0M.5.5-1e1-2").stroke("navy").strokeWidth(SvgLength.mm(0.3));
        svg.addG(g -> g.transform(t -> t.scale(1 / 30000.0).scale(30000)))
                .addRect(0, 0, 1, 1).width(SvgLength.percent(10)).height(SvgLength.em(0.5));
        svg.addText(10, 20, "").fontSize(SvgLength.pt(9)).addTspan("fitted").dx(1, 0.5).textLength(60)
                .lengthAdjust(LengthAdjust.SPACING_AND_GLYPHS)
                .textDecoration(TextDecoration.UNDERLINE, TextDecoration.LINE_THROUGH);
        SvgPath ring = svg.addDefs().addPath("M20 190A40 40 0 0 1 100 190").id("ring");
        svg.addText().fontSize(11).addTextPath(ring, "along the ").startOffset(SvgLength.percent(50))
                .textAnchor(TextAnchor.MIDDLE).addTspan("ring").fill("var(--accent, crimson)");
        effects(svg);
        return svg;
    }

    private static void effects(SvgRoot svg) {
        SvgPattern dots = svg.addPattern(p -> {
            p.id("dots").width(8).height(8).patternUnits(Units.USER_SPACE_ON_USE).patternTransform(t -> t.rotate(30));
            p.addCircle(4, 4, 2.5).fill("navy");
        });
        SvgClipPath star = svg.addClipPath(c -> c.id("star").addPolygon(30, 5, 45, 50, 8, 22, 52, 22, 15, 50)
                .clipRule(FillRule.NONZERO));
        svg.addLinearGradient(g -> g.id("fade").addStop(0, "white")).addStop(1, "black");
        SvgMask fadeOut = svg.addMask(m -> m.id("fadeOut").addRect(0, 0, 1, 1).fill("url(#fade)"))
                .maskContentUnits(Units.OBJECT_BOUNDING_BOX);
        SvgMarker arrow = svg.addMarker(m -> {
            m.id("arrow").viewBox(0, 0, 10, 10).ref(8, 5).size(5, 5).orient(SvgOrient.AUTO_START_REVERSE);
            m.addPolygon(0, 0, 10, 5, 0, 10);
        });
        SvgFilter shadow = svg.addFilter(f -> {
            f.id("shadow").colorInterpolationFilters(ColorInterpolation.SRGB);
            f.addFeGaussianBlur(2).in(FilterInput.SOURCE_ALPHA);
            SvgFeOffset offset = f.addFeOffset(3, 3).result("offset");
            SvgFeFlood red = f.addFeFlood(SvgColor.CRIMSON).floodOpacity(0.7).result("red");
            f.addFeComposite().in(red).in2(offset).operator(CompositeOperator.IN).result("shadow");
            f.addFeMerge(m -> {
                m.addFeMergeNode("shadow");
                m.addFeMergeNode(FilterInput.SOURCE_GRAPHIC);
            });
        });
        svg.addRect(0, 0, 60, 60).fill(dots).stroke("navy").clipPath(star);
        svg.addRect(270, 5, 40, 25).fill("purple").mask(fadeOut);
        svg.addPolyline(130, 60, 160, 45, 190, 60).fill("none").stroke("black").strokeWidth(2)
                .markerStart(arrow).markerEnd(arrow);
        svg.addRect(10, 70, 40, 25).fill("gold").filter(shadow);
    }

    /** A file with what makes reading hard: entities, CDATA, CR LF, prefixes, another namespace, values that stay text. */
    private static final String HARD = "<?xml version=\"1.0\"?>\r\n<!DOCTYPE svg [<!ENTITY c \"#f80\">]>\r\n"
            + "<s:svg xmlns:s=\"http://www.w3.org/2000/svg\" xmlns:xl=\"http://www.w3.org/1999/xlink\" width=\"5mm\""
            + " viewBox=\"0,0 10 10\">\r\n<s:style><![CDATA[rect { fill: &c }]]></s:style>"
            + "<s:rect width=\"10\" height=\"1e1\" fill=\"&c;\" stroke=\"inherit\" transform=\"rotate(45 5,5) scale(2)\"/>"
            + "<s:use xl:href=\"#a\"/><g xmlns=\"urn:other\"><rect/></g><!-- a\r\nb --><s:text x=\"1 2\">A &amp; &#66;</s:text>"
            + "</s:svg>";

    /** What the parser reads from the drawing as written, from {@link #HARD}, and from bytes in windows-1252. */
    private static String parsed(SvgRoot svg) {
        StringBuilder b = new StringBuilder();
        b.append(SvgParser.DEFAULT.parse(svg.toSvg()).toSvg()).append('\n');
        SvgRoot hard = SvgParser.DEFAULT.parse(HARD);
        b.append(hard.toSvg()).append('\n');
        b.append(hard.width().toSvg(NumberFormat.DEFAULT)).append(' ').append(hard.viewBox().toSvg(NumberFormat.DEFAULT)).append('\n');
        b.append(SvgParser.DEFAULT.withWhiteSpace(false).withTypedValues(false).parse(HARD).toSvg()).append('\n');
        String latin = "<?xml version=\"1.0\" encoding=\"windows-1252\"?><svg><title>??</title></svg>";
        byte[] bytes = new byte[latin.length()];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) latin.charAt(i);
        }
        int title = latin.indexOf("??");
        bytes[title] = (byte) 0x80;
        bytes[title + 1] = (byte) 0xe4;
        b.append(SvgParser.DEFAULT.parse(bytes).toSvg()).append('\n');
        b.append(refuses(() -> SvgParser.DEFAULT.parse("<svg><rect></svg"))).append(refuses(() -> SvgParser.DEFAULT.parse("<html/>")));
        return b.toString();
    }

    /** The drawing after some changes, pretty and compact, then a list of numbers and of problems. */
    public static String render() {
        SvgRoot svg = drawing();
        SvgG house = (SvgG) svg.findById("house");
        SvgG copy = house.copy().id("house2").transform(t -> t.translate(-40, 20));
        svg.insertBefore(house, copy);
        svg.find(e -> e.tag().equals("ellipse")).forEach(e -> e.childElements().get(0).detach());

        StringBuilder b = new StringBuilder();
        b.append(svg.toSvg());
        b.append(SvgWriter.COMPACT.withDecimals(2).withDeclaration(true).write(svg)).append('\n');
        double[] numbers = {0, -0.0, 1, -1, 0.1 + 0.2, 1.0 / 3, -2.0 / 3, 1e-5, 1e-7, 123456789.123456789, 4294967296.5,
                9007199254740993.0, 1e17, 0.9999999, -0.9999995, Math.PI, 1e6, 32767.9999};
        for (double number : numbers) {
            b.append(NumberFormat.DEFAULT.format(number)).append(' ');
        }
        b.append('\n');
        svg.addG().add(new SvgStop()).attribute("bogus", "1");
        svg.addUse().href("#gone");
        svg.addFilter().addFeTile().in("nothing");
        for (SvgProblem problem : SvgValidator.validate(svg)) {
            b.append(problem).append('\n');
        }
        for (SvgProblem problem : SvgValidator.validate(svg.tiny())) {
            b.append("tiny: ").append(problem).append('\n');
        }
        b.append(refuses(() -> svg.strokeWidth(Double.NaN))).append(refuses(() -> svg.fill("no-color")));
        b.append(parsed(drawing()));
        b.append(SvgBounds.DEFAULT.below(drawing())).append('\n');
        b.append(SvgBounds.DEFAULT.withStroke(true).withCurves(Path.Curves.CONTROL_POINTS)
                .withArcs(Path.Arcs.END_POINTS).below(SvgParser.DEFAULT.parse(HARD))).append('\n');
        SvgText variable = new SvgText().style("fill: red").fontWeightNumber(650).fontStretch("75%")
                .fontVariation("wght", 650.5).fontVariation("GRAD", -50);
        b.append(SvgWriter.COMPACT.withNamespaces(false).write(variable)).append('\n');
        variable.fontVariationSettings().forEach((axis, value) ->
                b.append(axis).append('=').append(NumberFormat.DEFAULT.format(value)).append(' '));
        b.append(NumberFormat.DEFAULT.format(variable.fontWeightNumber())).append('\n');
        Affine glyph = Affine.translate(100, 50).times(Affine.scale(0.02, -0.02)).times(Affine.skewX(-12));
        Path run = Path.of("m0 0 h300 v-500 q20 30 40 0 a50 30 20 1 0 100 0 z").transformed(glyph)
                .append(Path.of("m400 0 H500 c10 10 20 20 30 0 s5 5 10 0 Z").transformed(glyph));
        b.append(run).append('\n').append(run.bounds()).append('\n');
        triangulations(b);
        layers(b);
        return b.toString();
    }

    /** Scattered points, a grid with rounding errors, and a line: all triangles, and projections from all around. */
    private static void triangulations(StringBuilder b) {
        double[] scattered = new double[60];
        for (int i = 0; i < scattered.length; i++) {
            scattered[i] = i * i * 37 % 1009 / 7.0;
        }
        double noisy = 0.1 + 0.2;
        double[][] inputs = {scattered, {0, 0.3, 100, noisy, 200, 0.3, 0, 100, 100, 100 + noisy, 200, 100},
                {30, 10, 10, 10 / 3.0, 20, 20 / 3.0}, {5, 5}};
        for (double[] input : inputs) {
            Triangulation triangulation = Triangulation.of(input);
            for (int t = 0; t < triangulation.triangleCount(); t++) {
                b.append(triangulation.trianglePoint(t, 0)).append(' ').append(triangulation.trianglePoint(t, 1))
                        .append(' ').append(triangulation.trianglePoint(t, 2)).append("; ");
            }
            b.append('\n');
            for (int x = -50; x <= 250; x += 50) {
                for (int y = -50; y <= 250; y += 50) {
                    b.append(triangulation.triangleAt(x, y)).append(' ').append(triangulation.project(x, y))
                            .append(' ').append(triangulation.naturalNeighbors(x + 7, y + 3)).append('\n');
                }
            }
        }
        b.append(refuses(() -> Triangulation.of(1, 2, 3, 4, 1, 2))).append(refuses(Triangulation::of));
    }

    /** Drawings and boxes, taken apart, mixed, and put together again. */
    private static void layers(StringBuilder b) {
        SvgRoot a = drawing();
        SvgRoot c = drawing();
        ((SvgG) c.findById("house")).transform(t -> t.translate(50, 0).rotate(350)).opacity(0.5);
        c.addG(g -> g.id("new").transform(t -> t.translate(1, 2))).addPath("M0 0h9a5 5 0 0 1 9 9z").fill("none");
        LayeredView from = SvgLayers.of(a);
        LayeredView to = SvgLayers.of(c, Map.of("house", 3, "sun", -1), Map.of("new", new Emerge("house", false)));
        for (double t : new double[]{0, 0.3, 1}) {
            LayeredView mixed = ViewMixer.mix(from, to, t);
            b.append(mixed.paintOrder()).append(mixed.bounds("house")).append('\n').append(SvgLayers.draw(mixed).toSvg());
        }
        Transform turn = Transform.NONE.translate(10, 0).rotate(30, 5, 5).scale(2);
        LayeredView boxes = LayeredView.of(List.of(new Layer("one", turn, new BoxContent(10, 20, null)),
                new Layer("two", Transform.NONE, new BoxContent(1, 1, null))));
        LayeredView moved = boxes.map(layer -> layer.withTransform(turn.translate(1.0 / 3, 0))).renamed("copy-");
        for (LayeredView view : List.of(boxes.plus(moved), moved.without("copy-one"),
                ViewMixer.mix(List.of(boxes, moved, boxes.only("two")), new double[]{0.2, 0.5, 0.3}))) {
            for (Layer layer : view.layers()) {
                b.append(layer.id()).append(' ').append(layer.transform()).append(' ')
                        .append(NumberFormat.DEFAULT.format(layer.opacity())).append(' ').append(layer.bounds()).append('\n');
            }
        }
    }

    private static String refuses(Runnable action) {
        try {
            action.run();
            return "accepted\n";
        } catch (IllegalArgumentException e) {
            return e.getMessage() + "\n";
        }
    }
}
