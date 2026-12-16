package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAspectRatio;
import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IViewBox;
import com.calpano.vectorshapes.value.Keywords.BaseProfile;
import com.calpano.vectorshapes.value.Keywords.PlaybackOrder;
import com.calpano.vectorshapes.value.Keywords.SyncBehaviorDefault;
import com.calpano.vectorshapes.value.Keywords.TimelineBegin;
import com.calpano.vectorshapes.value.Keywords.Version;
import com.calpano.vectorshapes.value.Keywords.ZoomAndPan;
import com.calpano.vectorshapes.value.SvgLength;

/** A drawing. */
public final class SvgRoot extends SvgElement<SvgRoot>
        implements IExternal<SvgRoot>, IFocusable<SvgRoot>, IProperties<SvgRoot>, IViewBox<SvgRoot>, IAspectRatio<SvgRoot>, IMarked<SvgRoot>, IContainer<SvgRoot> {

    public SvgRoot() {
        super("svg");
    }

    /** A drawing of this size in user units, showing as many units of user space. */
    public SvgRoot(double width, double height) {
        this();
        width(width);
        height(height);
        viewBox(0, 0, width, height);
    }

    /** Says that the drawing is SVG Tiny 1.2. The validator then reports everything that is not. */
    public SvgRoot tiny() {
        return version(Version.V1_2).baseProfile(BaseProfile.TINY);
    }

    @Override
    SvgRoot create() {
        return new SvgRoot();
    }

    /** The version of SVG. Null if not set. */
    public Version version() {
        return get(SvgAttributes.VERSION);
    }

    /** The version of SVG. */
    public SvgRoot version(Version value) {
        return set(SvgAttributes.VERSION, value);
    }

    /** The profile of SVG. Null if not set. */
    public BaseProfile baseProfile() {
        return get(SvgAttributes.BASE_PROFILE);
    }

    /** The profile of SVG. */
    public SvgRoot baseProfile(BaseProfile value) {
        return set(SvgAttributes.BASE_PROFILE, value);
    }

    /** The width, 100% if not set. Null if not set. */
    public SvgLength width() {
        return get(SvgAttributes.ROOT_WIDTH);
    }

    /** The width, 100% if not set. */
    public SvgRoot width(SvgLength value) {
        return set(SvgAttributes.ROOT_WIDTH, value);
    }

    /** The height, 100% if not set. Null if not set. */
    public SvgLength height() {
        return get(SvgAttributes.ROOT_HEIGHT);
    }

    /** The height, 100% if not set. */
    public SvgRoot height(SvgLength value) {
        return set(SvgAttributes.ROOT_HEIGHT, value);
    }

    /** Whether the user may zoom and pan. Null if not set. */
    public ZoomAndPan zoomAndPan() {
        return get(SvgAttributes.ZOOM_AND_PAN);
    }

    /** Whether the user may zoom and pan. */
    public SvgRoot zoomAndPan(ZoomAndPan value) {
        return set(SvgAttributes.ZOOM_AND_PAN, value);
    }

    /** The media type of scripts that do not say. Null if not set. */
    public String contentScriptType() {
        return get(SvgAttributes.CONTENT_SCRIPT_TYPE);
    }

    /** The media type of scripts that do not say. */
    public SvgRoot contentScriptType(String value) {
        return set(SvgAttributes.CONTENT_SCRIPT_TYPE, value);
    }

    /** The time that represents the drawing best in a still image. Null if not set. */
    public String snapshotTime() {
        return get(SvgAttributes.SNAPSHOT_TIME);
    }

    /** The time that represents the drawing best in a still image. */
    public SvgRoot snapshotTime(String value) {
        return set(SvgAttributes.SNAPSHOT_TIME, value);
    }

    /** When time starts running. Null if not set. */
    public TimelineBegin timelineBegin() {
        return get(SvgAttributes.TIMELINE_BEGIN);
    }

    /** When time starts running. */
    public SvgRoot timelineBegin(TimelineBegin value) {
        return set(SvgAttributes.TIMELINE_BEGIN, value);
    }

    /** Whether the user may seek backwards. Null if not set. */
    public PlaybackOrder playbackOrder() {
        return get(SvgAttributes.PLAYBACK_ORDER);
    }

    /** Whether the user may seek backwards. */
    public SvgRoot playbackOrder(PlaybackOrder value) {
        return set(SvgAttributes.PLAYBACK_ORDER, value);
    }

    /** The {@code syncBehavior} of descendants that do not set one. Null if not set. */
    public SyncBehaviorDefault syncBehaviorDefault() {
        return get(SvgAttributes.SYNC_BEHAVIOR_DEFAULT);
    }

    /** The {@code syncBehavior} of descendants that do not set one. */
    public SvgRoot syncBehaviorDefault(SyncBehaviorDefault value) {
        return set(SvgAttributes.SYNC_BEHAVIOR_DEFAULT, value);
    }

    /** The {@code syncTolerance} of descendants that do not set one. Null if not set. */
    public String syncToleranceDefault() {
        return get(SvgAttributes.SYNC_TOLERANCE_DEFAULT);
    }

    /** The {@code syncTolerance} of descendants that do not set one. */
    public SvgRoot syncToleranceDefault(String value) {
        return set(SvgAttributes.SYNC_TOLERANCE_DEFAULT, value);
    }

    /** The width in user units. */
    public SvgRoot width(double value) {
        return width(SvgLength.user(value));
    }

    /** The height in user units. */
    public SvgRoot height(double value) {
        return height(SvgLength.user(value));
    }
}
