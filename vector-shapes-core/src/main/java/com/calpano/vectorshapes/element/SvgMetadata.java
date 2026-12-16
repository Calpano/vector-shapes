package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.ICharacterContent;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IMediaProperties;

/** Machine-readable data, for instance RDF added as {@link SvgRawXml}. */
public final class SvgMetadata extends SvgElement<SvgMetadata>
        implements IConditional<SvgMetadata>, IMediaProperties<SvgMetadata>, ICharacterContent<SvgMetadata> {

    public SvgMetadata() {
        super("metadata");
    }

    @Override
    SvgMetadata create() {
        return new SvgMetadata();
    }
}
