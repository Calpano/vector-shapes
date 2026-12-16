package com.calpano.vectorshapes.attribute;

/** The directions the focus can move in. */
public enum NavDirection {
    NEXT(SvgAttributes.NAV_NEXT),
    PREV(SvgAttributes.NAV_PREV),
    UP(SvgAttributes.NAV_UP),
    UP_RIGHT(SvgAttributes.NAV_UP_RIGHT),
    RIGHT(SvgAttributes.NAV_RIGHT),
    DOWN_RIGHT(SvgAttributes.NAV_DOWN_RIGHT),
    DOWN(SvgAttributes.NAV_DOWN),
    DOWN_LEFT(SvgAttributes.NAV_DOWN_LEFT),
    LEFT(SvgAttributes.NAV_LEFT),
    UP_LEFT(SvgAttributes.NAV_UP_LEFT);

    private final SvgAttribute<String> attribute;

    NavDirection(SvgAttribute<String> attribute) {
        this.attribute = attribute;
    }

    /** The attribute with the target, {@code nav-up} for instance. */
    public SvgAttribute<String> attribute() {
        return attribute;
    }
}
