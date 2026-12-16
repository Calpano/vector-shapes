package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.ICharacterContent;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.ILinking;

/** Code that runs on an event. */
public final class SvgHandler extends SvgElement<SvgHandler>
        implements IExternal<SvgHandler>, ILinking<SvgHandler>, IDescribed<SvgHandler>, ICharacterContent<SvgHandler> {

    public SvgHandler() {
        super("handler");
    }

    @Override
    SvgHandler create() {
        return new SvgHandler();
    }

    /** The media type of the code. Null if not set. */
    public String type() {
        return get(SvgAttributes.TYPE);
    }

    /** The media type of the code. */
    public SvgHandler type(String value) {
        return set(SvgAttributes.TYPE, value);
    }

    /** The event, {@code click} for instance. Null if not set. */
    public String evEvent() {
        return get(SvgAttributes.EV_EVENT);
    }

    /** The event, {@code click} for instance. */
    public SvgHandler evEvent(String value) {
        return set(SvgAttributes.EV_EVENT, value);
    }
}
