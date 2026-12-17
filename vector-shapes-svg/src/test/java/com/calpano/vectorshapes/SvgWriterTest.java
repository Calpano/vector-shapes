package com.calpano.vectorshapes;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgLinearGradient;
import com.calpano.vectorshapes.element.SvgRawXml;
import com.calpano.vectorshapes.element.SvgRect;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.value.IPaint;
import com.calpano.vectorshapes.value.SvgColor;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.write.SvgWriter;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The text that comes out. */
class SvgWriterTest {

    private static final SvgWriter BARE = SvgWriter.COMPACT.withNamespaces(false);

    @Test
    void writesADrawing() {
        SvgRoot svg = new SvgRoot(200, 100).tiny();
        svg.addTitle("A & B");
        SvgLinearGradient sky = svg.addDefs().addLinearGradient(g -> {
            g.id("sky").addStop(0, "white");
            g.addStop(1, SvgColor.BLUE);
        });
        svg.addRect(0, 0, 200, 100).fill(sky).stroke("none");
        svg.addG(g -> {
            g.id("dot").addCircle(10, 10, 2.50).fill("#f80");
        });
        svg.addUse(svg.findById("dot")).x(20);
        svg.addText(5, 50, "Hi ").fontSize(12).addTspan("there").fill("red");
        assertThat(svg.toSvg()).isEqualTo("""
                <svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" width="200" \
                height="100" viewBox="0 0 200 100" version="1.2" baseProfile="tiny">
                  <title>A &amp; B</title>
                  <defs>
                    <linearGradient id="sky">
                      <stop offset="0" stop-color="#ffffff"/>
                      <stop offset="1" stop-color="#0000ff"/>
                    </linearGradient>
                  </defs>
                  <rect x="0" y="0" width="200" height="100" fill="url(#sky)" stroke="none"/>
                  <g id="dot">
                    <circle cx="10" cy="10" r="2.5" fill="#ff8800"/>
                  </g>
                  <use xlink:href="#dot" x="20"/>
                  <text x="5" y="50" font-size="12">Hi <tspan fill="#ff0000">there</tspan></text>
                </svg>
                """);
    }

    @Test
    void aPartIsADocumentOfItsOwn() {
        assertThat(SvgWriter.FILE.write(new SvgRect().x(1))).startsWith("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        assertThat(SvgWriter.COMPACT.withDeclaration(true).write(new SvgRect().x(1))).isEqualTo(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><rect xmlns=\"http://www.w3.org/2000/svg\" x=\"1\"/>");
    }

    @Test
    void declaresXmlEventsWhenUsed() {
        SvgG g = new SvgG();
        g.addListener().event("click");
        assertThat(SvgWriter.COMPACT.write(g)).isEqualTo("<g xmlns=\"http://www.w3.org/2000/svg\""
                + " xmlns:ev=\"http://www.w3.org/2001/xml-events\"><ev:listener event=\"click\"/></g>");
    }

    @Test
    void escapes() {
        SvgG g = new SvgG().id("a\"<&>\n\t");
        g.addText(0, 0, "\"<&>\r\n😀");
        assertThat(BARE.write(g)).isEqualTo("<g id=\"a&quot;&lt;&amp;&gt;&#10;&#9;\"><text x=\"0\" y=\"0\">"
                + "\"&lt;&amp;&gt;&#13;\n😀</text></g>");
        assertThrows(IllegalArgumentException.class, () -> new SvgG().id("\u0000").toSvg());
        assertThrows(IllegalArgumentException.class, () -> new SvgG().id("\uD83D").toSvg());
    }

    @Test
    void rawXmlIsNotEscaped() {
        SvgG g = new SvgG();
        g.addMetadata().add(new SvgRawXml("<x:y xmlns:x=\"z\"/>"));
        assertThat(BARE.write(g)).isEqualTo("<g><metadata><x:y xmlns:x=\"z\"/></metadata></g>");
    }

    @Test
    void indentationNeverChangesText() {
        SvgG g = new SvgG();
        g.addText(t -> {
            t.addTspan("a");
            t.addTspan("b");
        });
        assertThat(SvgWriter.DEFAULT.withNamespaces(false).write(g))
                .isEqualTo("<g>\n  <text><tspan>a</tspan><tspan>b</tspan></text>\n</g>\n");
    }

    @Test
    void numbers() {
        NumberFormat format = NumberFormat.DEFAULT;
        assertThat(format.format(0.1 + 0.2)).isEqualTo("0.3");
        assertThat(format.format(-0.0)).isEqualTo("0");
        assertThat(format.format(-0.0000001)).isEqualTo("-0.0000001");
        assertThat(format.format(0.1 + 0.2 - 0.3)).isEqualTo("0");
        assertThat(format.format(1 / 3.0)).isEqualTo("0.333333");
        assertThat(format.format(1 / 30.0)).isEqualTo("0.0333333");
        assertThat(format.format(1 / 30000.0)).isEqualTo("0.0000333333");
        assertThat(format.format(0.09999999999)).isEqualTo("0.1");
        assertThat(NumberFormat.decimals(6).format(1 / 30.0)).isEqualTo("0.033333");
        assertThat(format.format(-1.05)).isEqualTo("-1.05");
        assertThat(format.format(1.9999999)).isEqualTo("2");
        assertThat(format.format(0.00001)).isEqualTo("0.00001");
        assertThat(format.format(12345678901.5)).isEqualTo("12345678901.5");
        assertThat(format.format(1e17)).isEqualTo("100000000000000000");
        assertThat(NumberFormat.decimals(0).format(2.5)).isEqualTo("3");
        assertThat(NumberFormat.decimals(9).format(1e-9)).isEqualTo("0.000000001");
        assertThat(BARE.withDecimals(1).write(new SvgRect().x(1.26))).isEqualTo("<rect x=\"1.3\"/>");
        assertThrows(IllegalArgumentException.class, () -> NumberFormat.decimals(10));
        assertThrows(IllegalArgumentException.class, () -> format.format(1e18));
    }

    @Test
    void factorsAreMoreExactThanDistances() {
        SvgRect rect = new SvgRect().transform(t -> t.translate(1 / 3.0, 0).scale(0.26458333).rotate(1 / 3.0, 1 / 3.0, 2)
                .matrix(1 / 3.0, 0, 0, 1, 1 / 3.0, 0));
        assertThat(rect.attribute("transform")).isEqualTo("translate(0.333333,0) scale(0.26458333)"
                + " rotate(0.333333333,0.333333,2) matrix(0.333333333,0,0,1,0.333333,0)");
        assertThat(BARE.withDecimals(2).write(rect)).contains("scale(0.26) rotate(0.33,0.33,2)");
    }

    @Test
    void namedColorsAreThoseOfTheSpecification() throws Exception {
        int count = 0;
        try (InputStream in = SvgWriterTest.class.getResourceAsStream("/spec/colors.tsv")) {
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (!line.startsWith("#")) {
                    String[] cells = line.split("\t");
                    SvgColor expected = new SvgColor(Integer.parseInt(cells[1]), Integer.parseInt(cells[2]),
                            Integer.parseInt(cells[3]));
                    assertThat(SvgColor.of(cells[0])).isEqualTo(expected);
                    assertThat(SvgColor.class.getField(cells[0].toUpperCase(Locale.ROOT)).get(null)).isEqualTo(expected);
                    count++;
                }
            }
        }
        assertThat(count).isEqualTo(147);
    }

    @Test
    void colorsWithAlphaAndHue() {
        assertThat(new SvgRect().fill(SvgColor.ORANGE.withAlpha(0.5)).attribute("fill")).isEqualTo("rgba(255,165,0,0.5)");
        assertThat(new SvgRect().fill("Transparent").attribute("fill")).isEqualTo("rgba(0,0,0,0)");
        assertThat(SvgColor.of("#f008")).isEqualTo(SvgColor.of("#ff000088"));
        assertThat(SvgColor.of("#ff0000ff")).isEqualTo(SvgColor.RED);
        assertThat(SvgColor.of("rgb(255 0 0 / 50%)")).isEqualTo(SvgColor.RED.withAlpha(0.5));
        assertThat(SvgColor.of("rgba(255, 0, 0, .5)")).isEqualTo(SvgColor.RED.withAlpha(0.5));
        assertThat(SvgColor.of("hsl(120, 100%, 25%)")).isEqualTo(SvgColor.GREEN);
        assertThat(SvgColor.hsl(0, 1, 0.5)).isEqualTo(SvgColor.RED);
        assertThat(SvgColor.hsl(-120, 1, 0.5)).isEqualTo(SvgColor.BLUE);
        assertThat(SvgColor.hsl(600, 1, 0.5)).isEqualTo(SvgColor.BLUE);
        assertThat(SvgColor.of("hsla(60deg 100% 50% / 0.25)")).isEqualTo(SvgColor.YELLOW.withAlpha(0.25));
        assertThrows(IllegalArgumentException.class, () -> SvgColor.RED.withAlpha(1.1));
        assertThrows(IllegalArgumentException.class, () -> SvgColor.RED.withAlpha(Double.NaN));
    }

    @Test
    void paintsAndLengths() {
        assertThat(new SvgRect().fill("url(#a) none").attribute("fill")).isEqualTo("url(#a) none");
        assertThat(new SvgRect().fill("currentColor").attribute("fill")).isEqualTo("currentColor");
        assertThat(new SvgRect().fill(IPaint.NONE).attribute("fill")).isEqualTo("none");
        assertThat(SvgColor.of("rgb(100%, 50%, 0%)")).isEqualTo(new SvgColor(255, 128, 0));
        assertThat(SvgColor.of("rgb(1, 2,3)")).isEqualTo(new SvgColor(1, 2, 3));
        assertThat(SvgColor.of("#FA0")).isEqualTo(SvgColor.of("#ffaa00"));
        for (String bad : new String[] {"", "#12", "#ggg", "rgb(1,2)", "rgb(1,2,3,4)", "rgb(256,0,0)", "#12345",
                "rgb(-1,0,0)", "rgb(4294967296,0,0)", "rgb(NaN,0,0)", "hsl(0,1,1)", "hsl(0,200%,50%)", "lab(1,2,3)", "reddish"}) {
            assertThrows(IllegalArgumentException.class, () -> SvgColor.of(bad), bad);
        }
        assertThat(new SvgRoot().width(SvgLength.mm(40)).attribute("width")).isEqualTo("40mm");
        assertThat(new SvgRect().strokeDasharray(new double[0]).attribute("stroke-dasharray")).isEqualTo("none");
    }
}
