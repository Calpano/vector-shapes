package com.calpano.vectorshapes;

import com.calpano.vectorshapes.attribute.CssDeclarations;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.element.SvgText;
import com.calpano.vectorshapes.read.SvgParser;
import com.calpano.vectorshapes.spec.SvgProblem;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgValidator;
import com.calpano.vectorshapes.value.FontVariations;
import com.calpano.vectorshapes.value.Keywords.FontWeight;
import com.calpano.vectorshapes.write.SvgWriter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Variable fonts: numeric weights, widths, and the axes in {@code style}. */
class FontVariationTest {

    private static String text(SvgText text) {
        return SvgWriter.COMPACT.withNamespaces(false).write(text);
    }

    @Test
    void axesGoIntoStyleAndKeepOtherDeclarations() {
        SvgText text = new SvgText().style("fill: red; font-variation-settings: normal");
        text.fontVariation("wght", 650).fontVariation("GRAD", -50);
        assertThat(text(text)).isEqualTo(
                "<text style=\"fill: red; font-variation-settings: 'wght' 650, 'GRAD' -50\"/>");
        assertThat(text.fontVariationSettings()).containsExactly("wght", 650.0, "GRAD", -50.0).inOrder();
        text.fontVariation("wght", 300);
        assertThat(text.fontVariationSettings()).containsExactly("wght", 300.0, "GRAD", -50.0).inOrder();
        text.fontVariationSettings(Map.of());
        assertThat(text.style()).isEqualTo("fill: red; font-variation-settings: normal");
        assertThat(text.fontVariationSettings()).isEmpty();
        text.fontVariationSettings(null);
        assertThat(text.style()).isEqualTo("fill: red");
        text.style(null).fontVariation("wdth", 75);
        assertThat(text(text)).isEqualTo("<text style=\"font-variation-settings: 'wdth' 75\"/>");
    }

    @Test
    void axesAreReadFromParsedStyle() {
        for (boolean typed : new boolean[] {true, false}) {
            SvgRoot root = SvgParser.DEFAULT.withTypedValues(typed).parse("<svg xmlns=\"http://www.w3.org/2000/svg\">"
                    + "<text id=\"t\" style=\"font-variation-settings: &quot;wght&quot; 650 , 'opsz' 12.5 !important\">"
                    + "x</text></svg>");
            SvgText text = (SvgText) root.findById("t");
            assertThat(text.fontVariationSettings()).containsExactly("wght", 650.0, "opsz", 12.5).inOrder();
        }
        assertThat(FontVariations.read("'wght'")).isNull();
        assertThat(FontVariations.read("wght 650")).isNull();
        assertThat(FontVariations.read("'wgh' 650")).isNull();
        assertThat(new SvgText().fontVariationSettings()).isNull();
    }

    @Test
    void badAxesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new SvgText().fontVariation("wgt", 1));
        assertThrows(IllegalArgumentException.class, () -> new SvgText().fontVariation("wg't", 1));
        assertThrows(IllegalArgumentException.class, () -> new SvgText().fontVariation("wght", Double.NaN));
        Map<String, Double> axes = new LinkedHashMap<>();
        axes.put("ital", Double.POSITIVE_INFINITY);
        assertThrows(IllegalArgumentException.class, () -> new SvgText().fontVariationSettings(axes));
    }

    @Test
    void numericWeights() {
        SvgText text = new SvgText().fontWeightNumber(650);
        assertThat(text(text)).isEqualTo("<text font-weight=\"650\"/>");
        assertThat(text.fontWeight()).isNull();
        assertThat(text.fontWeightNumber()).isEqualTo(650.0);
        text.fontWeightNumber(600);
        assertThat(text.fontWeight()).isEqualTo(FontWeight.W600);
        assertThat(text.fontWeightNumber()).isEqualTo(600.0);
        assertThat(text.fontWeight(FontWeight.BOLD).fontWeightNumber()).isEqualTo(700.0);
        assertThat(text.fontWeight(FontWeight.NORMAL).fontWeightNumber()).isEqualTo(400.0);
        assertThat(text.fontWeight(FontWeight.BOLDER).fontWeightNumber()).isNull();
        assertThat(text.fontWeightNumber(1).fontWeightNumber()).isEqualTo(1.0);
        assertThrows(IllegalArgumentException.class, () -> new SvgText().fontWeightNumber(0.5));
        assertThrows(IllegalArgumentException.class, () -> new SvgText().fontWeightNumber(1001));
        SvgRoot root = SvgParser.DEFAULT.parse(
                "<svg xmlns=\"http://www.w3.org/2000/svg\"><text id=\"t\" font-weight=\" 650 \">x</text></svg>");
        assertThat(((SvgText) root.findById("t")).fontWeightNumber()).isEqualTo(650.0);
    }

    @Test
    void stretchIsText() {
        assertThat(text(new SvgText().fontStretch("75%"))).isEqualTo("<text font-stretch=\"75%\"/>");
        assertThat(new SvgText().fontStretch("condensed").fontStretch()).isEqualTo("condensed");
    }

    @Test
    void onlyTheExtendedProfileHasThem() {
        SvgRoot root = new SvgRoot();
        root.addText(0, 0, "a").fontWeightNumber(650).fontStretch("75%").fontVariation("wght", 650);
        assertThat(SvgValidator.validate(root, SvgProfile.EXTENDED)).isEmpty();
        List<String> problems = new ArrayList<>();
        for (SvgProblem problem : SvgValidator.validate(root, SvgProfile.TINY)) {
            problems.add(problem.message());
        }
        assertThat(problems).containsExactly("SVG Tiny has only the font weights 100, 200 … 900: 650",
                "attribute is not allowed here: font-stretch", "attribute is not allowed here: style");
    }

    @Test
    void declarationsAreReplacedAtTheEnd() {
        assertThat(CssDeclarations.with(null, "fill", "red")).isEqualTo("fill: red");
        assertThat(CssDeclarations.with("FILL:blue;stroke:url(a;b);fill:green;", "fill", "red"))
                .isEqualTo("stroke:url(a;b); fill: red");
        assertThat(CssDeclarations.with("fill: blue", "fill", null)).isNull();
        assertThat(CssDeclarations.with("/* x */ fill: 'a;b'; ", "stroke", "red")).isEqualTo("fill: 'a;b'; stroke: red");
    }
}
