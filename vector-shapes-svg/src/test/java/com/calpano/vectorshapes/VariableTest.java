package com.calpano.vectorshapes;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgLinearGradient;
import com.calpano.vectorshapes.element.SvgRect;
import com.calpano.vectorshapes.element.SvgRoot;
import com.calpano.vectorshapes.layers.ViewMixer;
import com.calpano.vectorshapes.mix.SvgLayers;
import com.calpano.vectorshapes.read.SvgParser;
import com.calpano.vectorshapes.spec.SvgProblem;
import com.calpano.vectorshapes.spec.SvgProfile;
import com.calpano.vectorshapes.spec.SvgValidator;
import com.calpano.vectorshapes.value.IColor;
import com.calpano.vectorshapes.value.IPaint;
import com.calpano.vectorshapes.value.SvgColor;
import com.calpano.vectorshapes.value.SvgPaintReference;
import com.calpano.vectorshapes.value.SvgVariable;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** CSS variables as colors. */
class VariableTest {

    private static String again(String text) {
        return IPaint.of(text).toSvg(NumberFormat.DEFAULT);
    }

    @Test
    void readsAndWrites() {
        assertThat(IColor.of(" var( --Color-x_1 ) ")).isEqualTo(new SvgVariable("--Color-x_1"));
        assertThat(IColor.of("VAR(--größe)")).isEqualTo(new SvgVariable("--größe"));
        assertThat(IColor.of("var(--a,Red)")).isEqualTo(new SvgVariable("--a", SvgColor.RED));
        assertThat(again("var(--a, rgb(1, 2, 3))")).isEqualTo("var(--a, #010203)");
        assertThat(again("var(--a, var(--B, none))")).isEqualTo("var(--a, var(--B, none))");
        assertThat(IPaint.of("var(--a, url(#g) red)"))
                .isEqualTo(new SvgVariable("--a", new SvgPaintReference("#g", SvgColor.RED)));
        assertThat(IPaint.of("url(#g) var(--a)")).isEqualTo(new SvgPaintReference("#g", new SvgVariable("--a")));
    }

    @Test
    void refusesOthers() {
        for (String text : List.of("var()", "var(--)", "var(a)", "var(-a)", "var(--a b)", "var(--a", "var(--a,)",
                "var(--a, nocolor)", "var(--a) red", "var(--a) var(--b)", "var(--a;b)", "var(--a\")")) {
            assertWithMessage(text).that(assertThrows(IllegalArgumentException.class, () -> IColor.of(text))).isNotNull();
        }
        assertThrows(IllegalArgumentException.class, () -> new SvgVariable("accent"));
        assertThrows(IllegalArgumentException.class, () -> new SvgVariable(null));
    }

    @Test
    void inEveryColor() {
        SvgRoot svg = new SvgRoot(10, 10);
        SvgLinearGradient fade = svg.addLinearGradient(g -> g.id("fade").addStop(0, "var(--color-x)"));
        fade.addStop(1, new SvgVariable("--color-y", SvgColor.WHITE));
        svg.addRect(0, 0, 10, 10).fill(fade).stroke("var(--line)").color("var(--text)");
        svg.addFilter(f -> f.id("shadow").addFeDropShadow(1, 1, 1).floodColor("var(--shadow)"));
        String text = svg.toSvg();
        assertThat(text).contains("stop-color=\"var(--color-x)\"");
        assertThat(text).contains("stop-color=\"var(--color-y, #ffffff)\"");
        assertThat(text).contains("flood-color=\"var(--shadow)\"");
        assertThat(SvgValidator.validate(svg)).isEmpty();
        SvgRoot read = SvgParser.DEFAULT.parse(text);
        assertThat(read.toSvg()).isEqualTo(text);
        assertThat(((SvgRect) read.childElements().get(1)).stroke()).isEqualTo(new SvgVariable("--line"));
    }

    /** What it does not read stays the text it is. */
    @Test
    void otherTextIsKept() {
        SvgRoot read = SvgParser.DEFAULT.parse("<svg><rect fill=\"rgb(var(--a) / 50%)\" stroke=\"var(--a,)\"/></svg>");
        SvgRect rect = (SvgRect) read.childElements().get(0);
        assertThat(rect.fill()).isNull();
        assertThat(rect.attribute("fill")).isEqualTo("rgb(var(--a) / 50%)");
        assertThat(rect.attribute("stroke")).isEqualTo("var(--a,)");
    }

    @Test
    void isNotInTiny() {
        SvgRoot svg = new SvgRoot(10, 10);
        svg.addRect(0, 0, 1, 1).fill("var(--a, rgb(0 0 0 / 50%))");
        assertThat(SvgValidator.validate(svg, SvgProfile.TINY).stream().map(SvgProblem::toString).toList())
                .containsExactly("rect: colors with alpha are not in SVG Tiny: fill",
                        "rect: variables are not in SVG Tiny: fill");
    }

    /** Its value is not known here, so it is as text: that of the base. */
    @Test
    void isNotMixed() {
        SvgG a = new SvgG();
        a.addRect(0, 0, 10, 10).fill("var(--a)");
        SvgG b = new SvgG();
        b.addRect(0, 0, 20, 10).fill("red");
        assertThat(SvgLayers.draw(ViewMixer.mix(SvgLayers.of(a), SvgLayers.of(b), 0.5)).toSvg())
                .contains("width=\"15\" height=\"10\" fill=\"var(--a)\"");
    }
}
