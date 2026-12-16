package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.ILinking;

/** A hint to load something early. */
public final class SvgPrefetch extends SvgElement<SvgPrefetch>
        implements ILinking<SvgPrefetch>, IDescribed<SvgPrefetch> {

    public SvgPrefetch() {
        super("prefetch");
    }

    @Override
    SvgPrefetch create() {
        return new SvgPrefetch();
    }

    /** How many bytes to load. Null if not set. */
    public Double mediaSize() {
        return get(SvgAttributes.MEDIA_SIZE);
    }

    /** How many bytes to load. */
    public SvgPrefetch mediaSize(double value) {
        return set(SvgAttributes.MEDIA_SIZE, value);
    }

    /** How much playing time to load. Null if not set. */
    public String mediaTime() {
        return get(SvgAttributes.MEDIA_TIME);
    }

    /** How much playing time to load. */
    public SvgPrefetch mediaTime(String value) {
        return set(SvgAttributes.MEDIA_TIME, value);
    }

    /** The character encoding that the size refers to. Null if not set. */
    public String mediaCharacterEncoding() {
        return get(SvgAttributes.MEDIA_CHARACTER_ENCODING);
    }

    /** The character encoding that the size refers to. */
    public SvgPrefetch mediaCharacterEncoding(String value) {
        return set(SvgAttributes.MEDIA_CHARACTER_ENCODING, value);
    }

    /** The content encodings that the size refers to. Null if not set. */
    public String mediaContentEncodings() {
        return get(SvgAttributes.MEDIA_CONTENT_ENCODINGS);
    }

    /** The content encodings that the size refers to. */
    public SvgPrefetch mediaContentEncodings(String value) {
        return set(SvgAttributes.MEDIA_CONTENT_ENCODINGS, value);
    }

    /** The bandwidth needed, in bits per second. Null if not set. */
    public Double bandwidth() {
        return get(SvgAttributes.BANDWIDTH);
    }

    /** The bandwidth needed, in bits per second. */
    public SvgPrefetch bandwidth(double value) {
        return set(SvgAttributes.BANDWIDTH, value);
    }
}
