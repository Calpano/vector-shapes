package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.value.Keywords.Align;

import java.util.List;

/** The value of {@code preserveAspectRatio}. SVG Tiny has no {@code slice}, so {@code meet} needs no field. */
public record SvgAspectRatio(boolean defer, Align align) implements ISvgValue {

    public static SvgAspectRatio of(Align align) {
        return new SvgAspectRatio(false, align);
    }

    /**
     * Reads an alignment, maybe after {@code defer} and before {@code meet}. SVG Tiny has no {@code slice}.
     *
     * @throws IllegalArgumentException if it is none
     */
    public static SvgAspectRatio parse(String text) throws IllegalArgumentException {
        List<String> words = SvgNumbers.split(text.trim(), (char) 0);
        boolean defer = words.remove("defer");
        if (words.size() == 2 && words.get(1).equals("meet")) {
            words.remove(1);
        }
        if (words.size() == 1) {
            for (Align align : Align.values()) {
                if (align.keyword().equals(words.get(0))) {
                    return new SvgAspectRatio(defer, align);
                }
            }
        }
        throw new IllegalArgumentException("not a preserveAspectRatio: " + text);
    }

    @Override
    public String toSvg(NumberFormat format) {
        return (defer ? "defer " : "") + align.keyword();
    }
}
