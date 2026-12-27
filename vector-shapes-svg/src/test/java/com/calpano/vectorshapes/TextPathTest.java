package com.calpano.vectorshapes;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgPath;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.element.SvgText;
import com.calpano.vectorshapes.element.SvgTextPath;
import com.calpano.vectorshapes.read.SvgParser;
import com.calpano.vectorshapes.spec.SvgProblem;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgValidator;
import com.calpano.vectorshapes.value.Keywords.TextAnchor;
import com.calpano.vectorshapes.value.SvgLength;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;

/** Text along a path. */
class TextPathTest {

    private final SvgRoot svg = new SvgRoot(100, 100);
    private final SvgPath ring = svg.addDefs().addPath("M10 50A40 40 0 0 1 90 50").id("ring");

    private static List<String> problems(SvgRoot svg, SvgProfile profile) {
        return SvgValidator.validate(svg, profile).stream().map(SvgProblem::toString).toList();
    }

    @Test
    void writesAndReads() {
        SvgText text = svg.addText();
        SvgTextPath along = text.addTextPath(ring, "Hi ").startOffset(SvgLength.percent(50)).textAnchor(TextAnchor.MIDDLE)
                .classNames("label");
        along.addTspan("there").dy(-3);
        String written = "<text><textPath xlink:href=\"#ring\" startOffset=\"50%\" text-anchor=\"middle\" class=\"label\">"
                + "Hi <tspan dy=\"-3\">there</tspan></textPath></text>";
        assertThat(svg.toSvg()).contains(written);
        assertThat(problems(svg, SvgProfile.EXTENDED)).isEmpty();

        SvgRoot read = SvgParser.DEFAULT.parse(svg.toSvg());
        SvgTextPath again = (SvgTextPath) read.childElements().get(1).childElements().get(0);
        assertThat(again.href()).isEqualTo("#ring");
        assertThat(again.startOffset()).isNull();
        assertThat(again.length(SvgAttributes.START_OFFSET)).isEqualTo(SvgLength.percent(50));
        assertThat(again.textContent()).isEqualTo("Hi there");
        assertThat(read.toSvg()).isEqualTo(svg.toSvg());
    }

    @Test
    void offsetInUserUnits() {
        assertThat(new SvgTextPath().startOffset(12.5).startOffset()).isEqualTo(12.5);
    }

    @Test
    void whiteSpaceIsText() {
        String text = "<text><textPath xlink:href=\"#ring\"><tspan>a</tspan> <tspan>b</tspan></textPath></text>";
        SvgRoot read = SvgParser.DEFAULT.withWhiteSpace(false).parse("<svg xmlns=\"http://www.w3.org/2000/svg\""
                + " xmlns:xlink=\"http://www.w3.org/1999/xlink\">" + text + "</svg>");
        assertThat(read.toSvg()).contains(text);
        SvgText built = svg.addText();
        SvgTextPath along = built.addTextPath("#ring", "");
        along.clear().addTspan("a");
        along.addTspan("b");
        assertThat(svg.toSvg()).contains("<textPath xlink:href=\"#ring\"><tspan>a</tspan><tspan>b</tspan></textPath>");
    }

    @Test
    void validatorKnowsWhereItBelongs() {
        svg.addText(t -> t.addA("#x1").id("x1").add(new SvgTextPath()));
        assertThat(problems(svg, SvgProfile.EXTENDED)).isEmpty();
        svg.addG().add(new SvgTextPath());
        svg.addText(t -> t.addTspan().add(new SvgTextPath()));
        svg.addText(t -> t.addTextPath().add(new SvgTextPath()));
        svg.addTextArea().add(new SvgTextPath());
        svg.addText().addTextPath("#gone", "a");
        assertThat(problems(svg, SvgProfile.EXTENDED)).containsExactly(
                "textPath: element is not allowed in g",
                "textPath: element is not allowed in tspan",
                "textPath: element is not allowed in textPath",
                "textPath: element is not allowed in textArea",
                "textPath: xlink:href refers to an id that does not exist: gone");
    }

    @Test
    void isNotInTiny() {
        svg.addText().addTextPath(ring, "a");
        assertThat(problems(svg, SvgProfile.TINY)).contains("textPath: element is not in SVG Tiny");
    }
}
