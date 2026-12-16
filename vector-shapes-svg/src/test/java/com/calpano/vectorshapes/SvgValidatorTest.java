package com.calpano.vectorshapes;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgRect;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.element.SvgStop;
import com.calpano.vectorshapes.spec.SvgProblem;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgValidator;
import com.calpano.vectorshapes.value.Keywords.FilterInput;
import com.calpano.vectorshapes.value.Keywords.TextDecoration;
import com.calpano.vectorshapes.value.SvgColor;
import com.calpano.vectorshapes.value.SvgLength;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;

class SvgValidatorTest {

    private static List<String> problems(SvgElement<?> root) {
        return SvgValidator.validate(root).stream().map(SvgProblem::toString).toList();
    }

    @Test
    void acceptsWhatIsRight() {
        SvgRoot svg = new SvgRoot(10, 10).attribute("xmlns:my", "urn:my").attribute("my:x", "1");
        SvgRect rect = svg.addRect(0, 0, 1, 1).id("r").xmlId("r").attribute("data-k", "v");
        svg.addA("#r").addSwitch().addUse(rect);
        svg.addTextArea(t -> t.addTspan("a").addTbreak());
        svg.addText(t -> t.addA("http://example.com").addTspan("a").addTspan("b"));
        svg.addPath();
        assertThat(problems(svg)).isEmpty();
    }

    @Test
    void findsMisplacedAttributesAndChildren() {
        SvgRoot svg = new SvgRoot();
        svg.addCircle().set(SvgAttributes.RX, 1.0);
        svg.addG().add(new SvgStop());
        svg.addA("x").addG().id("g").addA("y");
        svg.addA("x").addSwitch().addA("y");
        svg.addG().addSwitch().addCharacters("text");
        svg.addText(t -> t.addTspan().addTbreak());
        assertThat(problems(svg)).containsExactly(
                "circle: attribute is not allowed here: rx",
                "stop: element is not allowed in g",
                "a: element is not allowed in switch",
                "switch: character data is not allowed here",
                "tbreak: element is not allowed in tspan");
    }

    @Test
    void findsDuplicateIdsAndDanglingReferences() {
        SvgRoot svg = new SvgRoot();
        svg.addRect().id("a").fill("url(#gone) none");
        svg.addRect().id("a");
        svg.addUse().href("#b");
        svg.addUse().href("other.svg#b");
        svg.addListener().observer("c").handler("#d");
        assertThat(problems(svg)).containsExactly(
                "rect #a: id is used more than once: a",
                "rect #a: fill refers to an id that does not exist: gone",
                "use: xlink:href refers to an id that does not exist: b",
                "ev:listener: observer refers to an id that does not exist: c",
                "ev:listener: handler refers to an id that does not exist: d");
    }

    @Test
    void holdsADrawingToTheProfileItDeclares() {
        SvgRoot svg = new SvgRoot();
        svg.addG().opacity(0.5);
        svg.addPath(p -> p.d(d -> d.moveTo(0, 0).arcTo(1, 1, 0, false, true, 2, 2).arcTo(1, 1, 0, false, true, 4, 4)));
        svg.addRect().fill(SvgColor.RED.withAlpha(0.5)).content("rgba(");
        svg.addRadialGradient().fx(0.1);
        assertThat(problems(svg)).isEmpty();
        List<String> expected = List.of("g: attribute is not allowed here: opacity", "path: arcs are not in SVG Tiny",
                "rect: colors with alpha are not in SVG Tiny: fill", "radialGradient: attribute is not allowed here: fx");
        assertThat(SvgValidator.validate(svg, SvgProfile.TINY).stream().map(SvgProblem::toString).toList())
                .isEqualTo(expected);
        assertThat(problems(svg.tiny())).isEqualTo(expected);
    }

    @Test
    void knowsEffects() {
        SvgRoot svg = new SvgRoot();
        svg.addClipPath(c -> c.id("c").add(new SvgG()));
        svg.addMask().id("m").addG().mask("url(#gone)");
        svg.addRect().clipPath("url(#c)").mask("url(#m)").filter("blur(2px)");
        assertThat(problems(svg)).containsExactly("g: element is not allowed in clipPath",
                "g: mask refers to an id that does not exist: gone");
    }

    @Test
    void findsFilterInputsThatAreNotThereYet() {
        SvgRoot svg = new SvgRoot();
        svg.addFilter(f -> {
            f.addFeGaussianBlur(2).in(FilterInput.SOURCE_ALPHA).result("blur");
            f.addFeBlend().in("blur").in2("later");
            f.addFeMerge(m -> {
                m.addFeMergeNode("blur");
                m.addFeMergeNode("nowhere");
            }).result("later");
        });
        assertThat(problems(svg)).containsExactly("feBlend: in2 is no result of an earlier step: later",
                "feMergeNode: in is no result of an earlier step: nowhere");
    }

    @Test
    void tinyHasNoEffects() {
        SvgRoot svg = new SvgRoot().tiny();
        svg.addFilter(f -> f.id("f").addFeOffset(1, 1));
        svg.addRect().filter("url(#f)");
        assertThat(problems(svg)).containsExactly("filter #f: element is not in SVG Tiny",
                "feOffset: element is not in SVG Tiny", "rect: attribute is not allowed here: filter");
    }

    @Test
    void findsPathsWithoutAStart() {
        SvgRoot svg = new SvgRoot();
        svg.addPath(p -> p.d(d -> d.lineTo(1, 1)));
        assertThat(problems(svg)).containsExactly("path: path data must start with a move");
    }

    @Test
    void tinyHasUnitsOnlyOnTheDrawing() {
        SvgRoot svg = new SvgRoot().width(SvgLength.mm(10)).height(SvgLength.percent(50));
        svg.addRect(0, 0, 1, 1).width(SvgLength.px(5));
        svg.addText(0, 0, "a").textLength(5).textDecoration(TextDecoration.UNDERLINE).addTspan("b").textLength(3);
        assertThat(problems(svg)).isEmpty();
        assertThat(SvgValidator.validate(svg, SvgProfile.TINY).stream().map(SvgProblem::toString).toList())
                .containsExactly("rect: this unit is not in SVG Tiny: width",
                        "text: attribute is not allowed here: textLength",
                        "text: attribute is not allowed here: text-decoration",
                        "tspan: attribute is not allowed here: textLength");
        svg.width(SvgLength.em(3));
        assertThat(SvgValidator.validate(svg, SvgProfile.TINY)).hasSize(5);
    }
}
