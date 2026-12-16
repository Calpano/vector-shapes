package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.DefaultAction;
import com.calpano.vectorshapes.value.Keywords.Phase;
import com.calpano.vectorshapes.value.Keywords.Propagate;

/** Connects an event with a {@code handler}. The only element in the XML Events namespace. */
public final class SvgListener extends SvgElement<SvgListener> {

    public SvgListener() {
        super("ev:listener");
    }

    @Override
    SvgListener create() {
        return new SvgListener();
    }

    /** The event, {@code click} for instance. Null if not set. */
    public String event() {
        return get(SvgAttributes.EVENT);
    }

    /** The event, {@code click} for instance. */
    public SvgListener event(String value) {
        return set(SvgAttributes.EVENT, value);
    }

    /** The id of the element that listens. Null if not set. */
    public String observer() {
        return get(SvgAttributes.OBSERVER);
    }

    /** The id of the element that listens. */
    public SvgListener observer(String value) {
        return set(SvgAttributes.OBSERVER, value);
    }

    /** The id of the element whose events count. Null if not set. */
    public String target() {
        return get(SvgAttributes.TARGET);
    }

    /** The id of the element whose events count. */
    public SvgListener target(String value) {
        return set(SvgAttributes.TARGET, value);
    }

    /** The IRI of the handler. Null if not set. */
    public String handler() {
        return get(SvgAttributes.HANDLER);
    }

    /** The IRI of the handler. */
    public SvgListener handler(String value) {
        return set(SvgAttributes.HANDLER, value);
    }

    /** When it is called. Null if not set. */
    public Phase phase() {
        return get(SvgAttributes.PHASE);
    }

    /** When it is called. */
    public SvgListener phase(Phase value) {
        return set(SvgAttributes.PHASE, value);
    }

    /** Whether the event travels on. Null if not set. */
    public Propagate propagate() {
        return get(SvgAttributes.PROPAGATE);
    }

    /** Whether the event travels on. */
    public SvgListener propagate(Propagate value) {
        return set(SvgAttributes.PROPAGATE, value);
    }

    /** Whether the default action happens. Null if not set. */
    public DefaultAction defaultAction() {
        return get(SvgAttributes.DEFAULT_ACTION);
    }

    /** Whether the default action happens. */
    public SvgListener defaultAction(DefaultAction value) {
        return set(SvgAttributes.DEFAULT_ACTION, value);
    }
}
