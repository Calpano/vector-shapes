package com.calpano.vectorshapes.trait;

/** A basic shape or path. */
public interface IShape<S extends IElement<S>> extends IEffects<S>, IConditional<S>, IFocusable<S>, ITransformable<S>, IProperties<S>, IDescribed<S>, IScripted<S>, IAnimatable<S> {
}
