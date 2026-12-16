package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IAspectRatio;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IMediaProperties;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IPositioned;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ISized;
import com.calpano.vectorshapes.trait.ISynchronized;
import com.calpano.vectorshapes.trait.ITimed;
import com.calpano.vectorshapes.trait.ITransformable;
import com.calpano.vectorshapes.value.Keywords.InitialVisibility;
import com.calpano.vectorshapes.value.Keywords.Overlay;
import com.calpano.vectorshapes.value.Keywords.TransformBehavior;

/** A video. */
public final class SvgVideo extends SvgElement<SvgVideo>
        implements ITimed<SvgVideo>, ISynchronized<SvgVideo>, IConditional<SvgVideo>, IFocusable<SvgVideo>, ITransformable<SvgVideo>, ILinking<SvgVideo>, IExternal<SvgVideo>, IMediaProperties<SvgVideo>, IEffects<SvgVideo>, IPositioned<SvgVideo>, ISized<SvgVideo>, IAspectRatio<SvgVideo>, IDescribed<SvgVideo>, IScripted<SvgVideo>, IAnimatable<SvgVideo> {

    public SvgVideo() {
        super("video");
    }

    @Override
    SvgVideo create() {
        return new SvgVideo();
    }

    /** The media type. Null if not set. */
    public String type() {
        return get(SvgAttributes.TYPE);
    }

    /** The media type. */
    public SvgVideo type(String value) {
        return set(SvgAttributes.TYPE, value);
    }

    /** Whether it is shown before it starts. Null if not set. */
    public InitialVisibility initialVisibility() {
        return get(SvgAttributes.INITIAL_VISIBILITY);
    }

    /** Whether it is shown before it starts. */
    public SvgVideo initialVisibility(InitialVisibility value) {
        return set(SvgAttributes.INITIAL_VISIBILITY, value);
    }

    /** Whether it is drawn on top of everything. Null if not set. */
    public Overlay overlay() {
        return get(SvgAttributes.OVERLAY);
    }

    /** Whether it is drawn on top of everything. */
    public SvgVideo overlay(Overlay value) {
        return set(SvgAttributes.OVERLAY, value);
    }

    /** Whether it is transformed, or pinned to a pixel position. Null if not set. */
    public TransformBehavior transformBehavior() {
        return get(SvgAttributes.TRANSFORM_BEHAVIOR);
    }

    /** Whether it is transformed, or pinned to a pixel position. */
    public SvgVideo transformBehavior(TransformBehavior value) {
        return set(SvgAttributes.TRANSFORM_BEHAVIOR, value);
    }
}
