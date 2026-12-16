package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.SyncBehavior;

/** A medium that keeps to the document's time. */
public interface ISynchronized<S extends IElement<S>> extends IElement<S> {

    /** How closely it does. Null if not set. */
    default SyncBehavior syncBehavior() {
        return get(SvgAttributes.SYNC_BEHAVIOR);
    }

    /** How closely it does. */
    default S syncBehavior(SyncBehavior value) {
        return set(SvgAttributes.SYNC_BEHAVIOR, value);
    }

    /** How far it may be off, as a clock value or {@code default}. Null if not set. */
    default String syncTolerance() {
        return get(SvgAttributes.SYNC_TOLERANCE);
    }

    /** How far it may be off, as a clock value or {@code default}. */
    default S syncTolerance(String value) {
        return set(SvgAttributes.SYNC_TOLERANCE, value);
    }

    /** Whether the others follow it. Null if not set. */
    default Boolean syncMaster() {
        return get(SvgAttributes.SYNC_MASTER);
    }

    /** Whether the others follow it. */
    default S syncMaster(boolean value) {
        return set(SvgAttributes.SYNC_MASTER, value);
    }
}
