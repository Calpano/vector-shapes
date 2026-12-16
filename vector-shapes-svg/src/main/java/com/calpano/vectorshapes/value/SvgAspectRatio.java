package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.value.Keywords.Align;

/** The value of {@code preserveAspectRatio}. SVG Tiny has no {@code slice}, so {@code meet} needs no field. */
public record SvgAspectRatio(boolean defer, Align align) implements ISvgValue {

    public static SvgAspectRatio of(Align align) {
        return new SvgAspectRatio(false, align);
    }

    @Override
    public String toSvg(NumberFormat format) {
        return (defer ? "defer " : "") + align.keyword();
    }
}
