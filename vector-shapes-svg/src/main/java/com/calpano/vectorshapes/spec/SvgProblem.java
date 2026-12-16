package com.calpano.vectorshapes.spec;

import com.calpano.vectorshapes.element.SvgElement;

/** Something that {@link SvgValidator} found, and the element that has it. */
public record SvgProblem(SvgElement<?> element, String message) {

    @Override
    public String toString() {
        String id = element.id();
        return element.tag() + (id == null ? "" : " #" + id) + ": " + message;
    }
}
