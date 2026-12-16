package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgDesc;
import com.calpano.vectorshapes.element.SvgMetadata;
import com.calpano.vectorshapes.element.SvgTitle;

import java.util.function.Consumer;

/** An element that can have a title, a description and metadata. */
public interface IDocumented<S extends IElement<S>> extends IElement<S> {

    /** Appends {@code title} and returns it. */
    default SvgTitle addTitle() {
        return add(new SvgTitle());
    }

    /** Appends {@code title}, hands it to the consumer, and returns it. */
    default SvgTitle addTitle(Consumer<SvgTitle> consumer) {
        return add(new SvgTitle(), consumer);
    }

    /** Appends a {@code title} with this text and returns it. */
    default SvgTitle addTitle(String text) {
        return addTitle().characters(text);
    }

    /** Appends {@code desc} and returns it. */
    default SvgDesc addDesc() {
        return add(new SvgDesc());
    }

    /** Appends {@code desc}, hands it to the consumer, and returns it. */
    default SvgDesc addDesc(Consumer<SvgDesc> consumer) {
        return add(new SvgDesc(), consumer);
    }

    /** Appends a {@code desc} with this text and returns it. */
    default SvgDesc addDesc(String text) {
        return addDesc().characters(text);
    }

    /** Appends {@code metadata} and returns it. */
    default SvgMetadata addMetadata() {
        return add(new SvgMetadata());
    }

    /** Appends {@code metadata}, hands it to the consumer, and returns it. */
    default SvgMetadata addMetadata(Consumer<SvgMetadata> consumer) {
        return add(new SvgMetadata(), consumer);
    }
}
