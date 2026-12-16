package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

/** Paint from a gradient, {@code pattern} or {@code solidColor} elsewhere, as {@code url(#id)}; fallback may be null. */
public record SvgPaintReference(String iri, IPaint fallback) implements IPaint {

    @Override
    public String toSvg(SvgNumberFormat format) {
        String url = "url(" + iri + ")";
        return fallback == null ? url : url + " " + fallback.toSvg(format);
    }
}
