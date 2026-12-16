package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;

import java.util.List;

/** Attributes that make an element depend on what the viewer supports; see {@code switch}. */
public interface IConditional<S extends IElement<S>> extends IElement<S> {

    /** Feature IRIs the viewer must support. Null if not set. */
    default List<String> requiredFeatures() {
        return get(SvgAttributes.REQUIRED_FEATURES);
    }

    /** Feature IRIs the viewer must support. */
    default S requiredFeatures(String... values) {
        return set(SvgAttributes.REQUIRED_FEATURES, List.of(values));
    }

    /** Extension IRIs the viewer must support. Null if not set. */
    default List<String> requiredExtensions() {
        return get(SvgAttributes.REQUIRED_EXTENSIONS);
    }

    /** Extension IRIs the viewer must support. */
    default S requiredExtensions(String... values) {
        return set(SvgAttributes.REQUIRED_EXTENSIONS, List.of(values));
    }

    /** Media types the viewer must support. Null if not set. */
    default List<String> requiredFormats() {
        return get(SvgAttributes.REQUIRED_FORMATS);
    }

    /** Media types the viewer must support. */
    default S requiredFormats(String... values) {
        return set(SvgAttributes.REQUIRED_FORMATS, List.of(values));
    }

    /** Font families that must be available. Null if not set. */
    default List<String> requiredFonts() {
        return get(SvgAttributes.REQUIRED_FONTS);
    }

    /** Font families that must be available. */
    default S requiredFonts(String... values) {
        return set(SvgAttributes.REQUIRED_FONTS, List.of(values));
    }

    /** Languages of which the user must prefer one. Null if not set. */
    default List<String> systemLanguage() {
        return get(SvgAttributes.SYSTEM_LANGUAGE);
    }

    /** Languages of which the user must prefer one. */
    default S systemLanguage(String... values) {
        return set(SvgAttributes.SYSTEM_LANGUAGE, List.of(values));
    }
}
