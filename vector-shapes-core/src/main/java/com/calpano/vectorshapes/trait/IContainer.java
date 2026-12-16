package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgAnimation;
import com.calpano.vectorshapes.element.SvgAudio;
import com.calpano.vectorshapes.element.SvgClipPath;
import com.calpano.vectorshapes.element.SvgDefs;
import com.calpano.vectorshapes.element.SvgFilter;
import com.calpano.vectorshapes.element.SvgFont;
import com.calpano.vectorshapes.element.SvgFontFace;
import com.calpano.vectorshapes.element.SvgForeignObject;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgImage;
import com.calpano.vectorshapes.element.SvgLinearGradient;
import com.calpano.vectorshapes.element.SvgListener;
import com.calpano.vectorshapes.element.SvgMarker;
import com.calpano.vectorshapes.element.SvgMask;
import com.calpano.vectorshapes.element.SvgPattern;
import com.calpano.vectorshapes.element.SvgPrefetch;
import com.calpano.vectorshapes.element.SvgRadialGradient;
import com.calpano.vectorshapes.element.SvgScript;
import com.calpano.vectorshapes.element.SvgSolidColor;
import com.calpano.vectorshapes.element.SvgTextArea;
import com.calpano.vectorshapes.element.SvgVideo;

import java.util.function.Consumer;

/** An element that groups others. */
public interface IContainer<S extends IElement<S>> extends IEffects<S>, IContainsShapes<S>, IContainsLinks<S>, IDescribed<S>, IScripted<S>, IAnimatable<S> {

    /** Appends {@code g} and returns it. */
    default SvgG addG() {
        return add(new SvgG());
    }

    /** Appends {@code g}, hands it to the consumer, and returns it. */
    default SvgG addG(Consumer<SvgG> consumer) {
        return add(new SvgG(), consumer);
    }

    /** Appends {@code defs} and returns it. */
    default SvgDefs addDefs() {
        return add(new SvgDefs());
    }

    /** Appends {@code defs}, hands it to the consumer, and returns it. */
    default SvgDefs addDefs(Consumer<SvgDefs> consumer) {
        return add(new SvgDefs(), consumer);
    }

    /** Appends {@code textArea} and returns it. */
    default SvgTextArea addTextArea() {
        return add(new SvgTextArea());
    }

    /** Appends {@code textArea}, hands it to the consumer, and returns it. */
    default SvgTextArea addTextArea(Consumer<SvgTextArea> consumer) {
        return add(new SvgTextArea(), consumer);
    }

    /** Appends {@code image} and returns it. */
    default SvgImage addImage() {
        return add(new SvgImage());
    }

    /** Appends {@code image}, hands it to the consumer, and returns it. */
    default SvgImage addImage(Consumer<SvgImage> consumer) {
        return add(new SvgImage(), consumer);
    }

    /** Appends an image and returns it. */
    default SvgImage addImage(double x, double y, double width, double height, String href) {
        return addImage().x(x).y(y).width(width).height(height).href(href);
    }

    /** Appends {@code linearGradient} and returns it. */
    default SvgLinearGradient addLinearGradient() {
        return add(new SvgLinearGradient());
    }

    /** Appends {@code linearGradient}, hands it to the consumer, and returns it. */
    default SvgLinearGradient addLinearGradient(Consumer<SvgLinearGradient> consumer) {
        return add(new SvgLinearGradient(), consumer);
    }

    /** Appends {@code radialGradient} and returns it. */
    default SvgRadialGradient addRadialGradient() {
        return add(new SvgRadialGradient());
    }

    /** Appends {@code radialGradient}, hands it to the consumer, and returns it. */
    default SvgRadialGradient addRadialGradient(Consumer<SvgRadialGradient> consumer) {
        return add(new SvgRadialGradient(), consumer);
    }

    /** Appends {@code solidColor} and returns it. */
    default SvgSolidColor addSolidColor() {
        return add(new SvgSolidColor());
    }

    /** Appends {@code solidColor}, hands it to the consumer, and returns it. */
    default SvgSolidColor addSolidColor(Consumer<SvgSolidColor> consumer) {
        return add(new SvgSolidColor(), consumer);
    }

    /** Appends {@code animation} and returns it. */
    default SvgAnimation addAnimation() {
        return add(new SvgAnimation());
    }

    /** Appends {@code animation}, hands it to the consumer, and returns it. */
    default SvgAnimation addAnimation(Consumer<SvgAnimation> consumer) {
        return add(new SvgAnimation(), consumer);
    }

    /** Appends {@code audio} and returns it. */
    default SvgAudio addAudio() {
        return add(new SvgAudio());
    }

    /** Appends {@code audio}, hands it to the consumer, and returns it. */
    default SvgAudio addAudio(Consumer<SvgAudio> consumer) {
        return add(new SvgAudio(), consumer);
    }

    /** Appends {@code video} and returns it. */
    default SvgVideo addVideo() {
        return add(new SvgVideo());
    }

    /** Appends {@code video}, hands it to the consumer, and returns it. */
    default SvgVideo addVideo(Consumer<SvgVideo> consumer) {
        return add(new SvgVideo(), consumer);
    }

    /** Appends {@code foreignObject} and returns it. */
    default SvgForeignObject addForeignObject() {
        return add(new SvgForeignObject());
    }

    /** Appends {@code foreignObject}, hands it to the consumer, and returns it. */
    default SvgForeignObject addForeignObject(Consumer<SvgForeignObject> consumer) {
        return add(new SvgForeignObject(), consumer);
    }

    /** Appends {@code font} and returns it. */
    default SvgFont addFont() {
        return add(new SvgFont());
    }

    /** Appends {@code font}, hands it to the consumer, and returns it. */
    default SvgFont addFont(Consumer<SvgFont> consumer) {
        return add(new SvgFont(), consumer);
    }

    /** Appends {@code font-face} and returns it. */
    default SvgFontFace addFontFace() {
        return add(new SvgFontFace());
    }

    /** Appends {@code font-face}, hands it to the consumer, and returns it. */
    default SvgFontFace addFontFace(Consumer<SvgFontFace> consumer) {
        return add(new SvgFontFace(), consumer);
    }

    /** Appends {@code prefetch} and returns it. */
    default SvgPrefetch addPrefetch() {
        return add(new SvgPrefetch());
    }

    /** Appends {@code prefetch}, hands it to the consumer, and returns it. */
    default SvgPrefetch addPrefetch(Consumer<SvgPrefetch> consumer) {
        return add(new SvgPrefetch(), consumer);
    }

    /** Appends {@code script} and returns it. */
    default SvgScript addScript() {
        return add(new SvgScript());
    }

    /** Appends {@code script}, hands it to the consumer, and returns it. */
    default SvgScript addScript(Consumer<SvgScript> consumer) {
        return add(new SvgScript(), consumer);
    }

    /** Appends {@code listener} and returns it. */
    default SvgListener addListener() {
        return add(new SvgListener());
    }

    /** Appends {@code listener}, hands it to the consumer, and returns it. */
    default SvgListener addListener(Consumer<SvgListener> consumer) {
        return add(new SvgListener(), consumer);
    }

    /** Appends {@code clipPath} and returns it. */
    default SvgClipPath addClipPath() {
        return add(new SvgClipPath());
    }

    /** Appends {@code clipPath}, hands it to the consumer, and returns it. */
    default SvgClipPath addClipPath(Consumer<SvgClipPath> consumer) {
        return add(new SvgClipPath(), consumer);
    }

    /** Appends {@code mask} and returns it. */
    default SvgMask addMask() {
        return add(new SvgMask());
    }

    /** Appends {@code mask}, hands it to the consumer, and returns it. */
    default SvgMask addMask(Consumer<SvgMask> consumer) {
        return add(new SvgMask(), consumer);
    }

    /** Appends {@code pattern} and returns it. */
    default SvgPattern addPattern() {
        return add(new SvgPattern());
    }

    /** Appends {@code pattern}, hands it to the consumer, and returns it. */
    default SvgPattern addPattern(Consumer<SvgPattern> consumer) {
        return add(new SvgPattern(), consumer);
    }

    /** Appends {@code marker} and returns it. */
    default SvgMarker addMarker() {
        return add(new SvgMarker());
    }

    /** Appends {@code marker}, hands it to the consumer, and returns it. */
    default SvgMarker addMarker(Consumer<SvgMarker> consumer) {
        return add(new SvgMarker(), consumer);
    }

    /** Appends {@code filter} and returns it. */
    default SvgFilter addFilter() {
        return add(new SvgFilter());
    }

    /** Appends {@code filter}, hands it to the consumer, and returns it. */
    default SvgFilter addFilter(Consumer<SvgFilter> consumer) {
        return add(new SvgFilter(), consumer);
    }
}
