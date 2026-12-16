package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.value.Keywords.XLinkActuate;
import com.calpano.vectorshapes.value.Keywords.XLinkShow;

/** An element that refers to something by {@code xlink:href}. */
public interface ILinking<S extends IElement<S>> extends IElement<S> {

    /** What is referred to, {@code #id} for elements of the same drawing. Null if not set. */
    default String href() {
        return get(SvgAttributes.XLINK_HREF);
    }

    /** What is referred to, {@code #id} for elements of the same drawing. */
    default S href(String value) {
        return set(SvgAttributes.XLINK_HREF, value);
    }

    /** A title of the link, for people. Null if not set. */
    default String xlinkTitle() {
        return get(SvgAttributes.XLINK_TITLE);
    }

    /** A title of the link, for people. */
    default S xlinkTitle(String value) {
        return set(SvgAttributes.XLINK_TITLE, value);
    }

    /** The IRI of a role. Null if not set. */
    default String xlinkRole() {
        return get(SvgAttributes.XLINK_ROLE);
    }

    /** The IRI of a role. */
    default S xlinkRole(String value) {
        return set(SvgAttributes.XLINK_ROLE, value);
    }

    /** The IRI of an arc role. Null if not set. */
    default String xlinkArcrole() {
        return get(SvgAttributes.XLINK_ARCROLE);
    }

    /** The IRI of an arc role. */
    default S xlinkArcrole(String value) {
        return set(SvgAttributes.XLINK_ARCROLE, value);
    }

    /** What following the link does. Null if not set. */
    default XLinkShow xlinkShow() {
        return get(SvgAttributes.XLINK_SHOW);
    }

    /** What following the link does. */
    default S xlinkShow(XLinkShow value) {
        return set(SvgAttributes.XLINK_SHOW, value);
    }

    /** When the link is followed. Null if not set. */
    default XLinkActuate xlinkActuate() {
        return get(SvgAttributes.XLINK_ACTUATE);
    }

    /** When the link is followed. */
    default S xlinkActuate(XLinkActuate value) {
        return set(SvgAttributes.XLINK_ACTUATE, value);
    }

    /** Always {@code simple}. Null if not set. */
    default String xlinkType() {
        return get(SvgAttributes.XLINK_TYPE);
    }

    /** Always {@code simple}. */
    default S xlinkType(String value) {
        return set(SvgAttributes.XLINK_TYPE, value);
    }

    /** Refers to an element of the same drawing, which must have an id already. */
    default S href(SvgElement<?> target) {
        return href(References.iri(target.id()));
    }
}
