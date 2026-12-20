package com.calpano.vectorshapes;

import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.read.SvgParser;
import com.calpano.vectorshapes.value.SvgLength;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

/** Reading values out of a parsed drawing: properties, lengths and text. */
class ReadingTest {

    private static final String FILE = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"123px\" height=\"5\">"
            + "<rect id=\"plantuml\" style=\"stroke:#181818;stroke-width:0.5;\" fill=\"#fff\" x=\"10.50\"/>"
            + "<rect id=\"ours\" stroke=\"#181818\" width=\"inherit\"/>"
            + "<rect id=\"both\" stroke=\"red\" style=\"STROKE: blue !important; stroke: green\"/>"
            + "<rect id=\"tricky\" style=\"/* fill:red */ fill: url(data:image/png;base64,AA==); font-family: 'a;b'\"/>"
            + "<text id=\"t\">A &amp; <tspan>B</tspan><!-- c --> C</text>"
            + "</svg>";

    private static SvgElement<?> element(boolean typed, String id) {
        return SvgParser.DEFAULT.withTypedValues(typed).parse(FILE).findById(id);
    }

    @Test
    void styleOrAttribute() {
        for (boolean typed : new boolean[] {true, false}) {
            assertThat(element(typed, "plantuml").styleOrAttribute("stroke")).isEqualTo("#181818");
            assertThat(element(typed, "plantuml").styleOrAttribute("stroke-width")).isEqualTo("0.5");
            assertThat(element(typed, "ours").styleOrAttribute("stroke")).isEqualTo("#181818");
            assertThat(element(typed, "ours").styleOrAttribute("fill")).isNull();
            assertThat(element(typed, "both").styleOrAttribute("stroke")).isEqualTo("green");
            assertThat(element(typed, "tricky").styleOrAttribute("fill")).isEqualTo("url(data:image/png;base64,AA==)");
            assertThat(element(typed, "tricky").styleOrAttribute("font-family")).isEqualTo("'a;b'");
        }
        assertThat(element(false, "plantuml").styleOrAttribute("fill")).isEqualTo("#fff");
        assertThat(element(true, "plantuml").styleOrAttribute("fill")).isEqualTo("#ffffff");
    }

    @Test
    void lengthInBothModes() {
        for (boolean typed : new boolean[] {true, false}) {
            SvgRoot root = SvgParser.DEFAULT.withTypedValues(typed).parse(FILE);
            assertThat(root.lengthOf("width")).isEqualTo(SvgLength.px(123));
            assertThat(root.lengthOf("width").userUnits()).isEqualTo(123);
            assertThat(root.lengthOf("height")).isEqualTo(SvgLength.user(5));
            assertThat(root.findById("ours").lengthOf("width")).isNull();
            assertThat(root.findById("plantuml").lengthOf("x").userUnits()).isEqualTo(10.5);
            assertThat(root.lengthOf("missing")).isNull();
        }
    }

    @Test
    void attributeTextDependsOnTheMode() {
        assertThat(element(true, "plantuml").attribute("x")).isEqualTo("10.5");
        assertThat(element(false, "plantuml").attribute("x")).isEqualTo("10.50");
    }

    @Test
    void textContentOfTextAndTspan() {
        assertThat(element(true, "t").textContent()).isEqualTo("A & B C");
        assertThat(element(true, "plantuml").textContent()).isEmpty();
    }
}
