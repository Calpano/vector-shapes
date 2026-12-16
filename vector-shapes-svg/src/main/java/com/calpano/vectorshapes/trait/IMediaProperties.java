package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.IPaint;
import com.calpano.vectorshapes.value.Keywords.BufferedRendering;
import com.calpano.vectorshapes.value.Keywords.Display;
import com.calpano.vectorshapes.value.Keywords.ImageRendering;
import com.calpano.vectorshapes.value.Keywords.PointerEvents;
import com.calpano.vectorshapes.value.Keywords.ShapeRendering;
import com.calpano.vectorshapes.value.Keywords.TextRendering;
import com.calpano.vectorshapes.value.Keywords.Visibility;

/** The properties that make sense for media too. */
public interface IMediaProperties<S extends IElement<S>> extends IElement<S> {

    /** The volume, 0 to 1. Null if not set. */
    default Double audioLevel() {
        return get(SvgAttributes.AUDIO_LEVEL);
    }

    /** The volume, 0 to 1. */
    default S audioLevel(double value) {
        return set(SvgAttributes.AUDIO_LEVEL, value);
    }

    /** A hint whether to cache the rendered element. Null if not set. */
    default BufferedRendering bufferedRendering() {
        return get(SvgAttributes.BUFFERED_RENDERING);
    }

    /** A hint whether to cache the rendered element. */
    default S bufferedRendering(BufferedRendering value) {
        return set(SvgAttributes.BUFFERED_RENDERING, value);
    }

    /** Whether the element is rendered at all. Null if not set. */
    default Display display() {
        return get(SvgAttributes.DISPLAY);
    }

    /** Whether the element is rendered at all. */
    default S display(Display value) {
        return set(SvgAttributes.DISPLAY, value);
    }

    /** What image scaling favors. Null if not set. */
    default ImageRendering imageRendering() {
        return get(SvgAttributes.IMAGE_RENDERING);
    }

    /** What image scaling favors. */
    default S imageRendering(ImageRendering value) {
        return set(SvgAttributes.IMAGE_RENDERING, value);
    }

    /** What the pointer can hit. Null if not set. */
    default PointerEvents pointerEvents() {
        return get(SvgAttributes.POINTER_EVENTS);
    }

    /** What the pointer can hit. */
    default S pointerEvents(PointerEvents value) {
        return set(SvgAttributes.POINTER_EVENTS, value);
    }

    /** What drawing shapes favors. Null if not set. */
    default ShapeRendering shapeRendering() {
        return get(SvgAttributes.SHAPE_RENDERING);
    }

    /** What drawing shapes favors. */
    default S shapeRendering(ShapeRendering value) {
        return set(SvgAttributes.SHAPE_RENDERING, value);
    }

    /** What drawing text favors. Null if not set. */
    default TextRendering textRendering() {
        return get(SvgAttributes.TEXT_RENDERING);
    }

    /** What drawing text favors. */
    default S textRendering(TextRendering value) {
        return set(SvgAttributes.TEXT_RENDERING, value);
    }

    /** The background of the viewport; a color or none. Null if not set. */
    default IPaint viewportFill() {
        return get(SvgAttributes.VIEWPORT_FILL);
    }

    /** The background of the viewport; a color or none. */
    default S viewportFill(IPaint value) {
        return set(SvgAttributes.VIEWPORT_FILL, value);
    }

    /** The background of the viewport; a color or none. Read by {@link IPaint#of}. */
    default S viewportFill(String value) {
        return set(SvgAttributes.VIEWPORT_FILL, IPaint.of(value));
    }

    /** The opacity of the background, 0 to 1. Null if not set. */
    default Double viewportFillOpacity() {
        return get(SvgAttributes.VIEWPORT_FILL_OPACITY);
    }

    /** The opacity of the background, 0 to 1. */
    default S viewportFillOpacity(double value) {
        return set(SvgAttributes.VIEWPORT_FILL_OPACITY, value);
    }

    /** Whether the element is painted. Null if not set. */
    default Visibility visibility() {
        return get(SvgAttributes.VISIBILITY);
    }

    /** Whether the element is painted. */
    default S visibility(Visibility value) {
        return set(SvgAttributes.VISIBILITY, value);
    }
}
