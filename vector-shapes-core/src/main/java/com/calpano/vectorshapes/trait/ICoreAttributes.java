package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.XmlSpace;

import java.util.List;

/** Attributes that every element takes. */
public interface ICoreAttributes<S extends IElement<S>> extends IElement<S> {

    /** The name that others refer to. Must be unique in the drawing. Null if not set. */
    default String id() {
        return get(SvgAttributes.ID);
    }

    /** The name that others refer to. Must be unique in the drawing. */
    default S id(String value) {
        return set(SvgAttributes.ID, value);
    }

    /** The same as {@code id}, as plain XML has it. Null if not set. */
    default String xmlId() {
        return get(SvgAttributes.XML_ID);
    }

    /** The same as {@code id}, as plain XML has it. */
    default S xmlId(String value) {
        return set(SvgAttributes.XML_ID, value);
    }

    /** The classes of the element. Null if not set. */
    default List<String> classNames() {
        return get(SvgAttributes.CLASS);
    }

    /** The classes of the element. */
    default S classNames(String... values) {
        return set(SvgAttributes.CLASS, List.of(values));
    }

    /** What relative IRIs are relative to. Null if not set. */
    default String xmlBase() {
        return get(SvgAttributes.XML_BASE);
    }

    /** What relative IRIs are relative to. */
    default S xmlBase(String value) {
        return set(SvgAttributes.XML_BASE, value);
    }

    /** The language of text, like {@code en-GB}. Null if not set. */
    default String xmlLang() {
        return get(SvgAttributes.XML_LANG);
    }

    /** The language of text, like {@code en-GB}. */
    default S xmlLang(String value) {
        return set(SvgAttributes.XML_LANG, value);
    }

    /** How white space is treated. Null if not set. */
    default XmlSpace xmlSpace() {
        return get(SvgAttributes.XML_SPACE);
    }

    /** How white space is treated. */
    default S xmlSpace(XmlSpace value) {
        return set(SvgAttributes.XML_SPACE, value);
    }

    /** The role of the element, for accessibility. Null if not set. */
    default String role() {
        return get(SvgAttributes.ROLE);
    }

    /** The role of the element, for accessibility. */
    default S role(String value) {
        return set(SvgAttributes.ROLE, value);
    }

    /** RDFa: the relation to another resource. Null if not set. */
    default String rel() {
        return get(SvgAttributes.REL);
    }

    /** RDFa: the relation to another resource. */
    default S rel(String value) {
        return set(SvgAttributes.REL, value);
    }

    /** RDFa: the reverse relation. Null if not set. */
    default String rev() {
        return get(SvgAttributes.REV);
    }

    /** RDFa: the reverse relation. */
    default S rev(String value) {
        return set(SvgAttributes.REV, value);
    }

    /** RDFa: what the element is about. Null if not set. */
    default String about() {
        return get(SvgAttributes.ABOUT);
    }

    /** RDFa: what the element is about. */
    default S about(String value) {
        return set(SvgAttributes.ABOUT, value);
    }

    /** RDFa: the property its content is the value of. Null if not set. */
    default String property() {
        return get(SvgAttributes.PROPERTY);
    }

    /** RDFa: the property its content is the value of. */
    default S property(String value) {
        return set(SvgAttributes.PROPERTY, value);
    }

    /** RDFa: the resource it relates to. Null if not set. */
    default String resource() {
        return get(SvgAttributes.RESOURCE);
    }

    /** RDFa: the resource it relates to. */
    default S resource(String value) {
        return set(SvgAttributes.RESOURCE, value);
    }

    /** RDFa: its types. Null if not set. */
    default String typeof() {
        return get(SvgAttributes.TYPEOF);
    }

    /** RDFa: its types. */
    default S typeof(String value) {
        return set(SvgAttributes.TYPEOF, value);
    }

    /** RDFa: the type of its content. Null if not set. */
    default String datatype() {
        return get(SvgAttributes.DATATYPE);
    }

    /** RDFa: the type of its content. */
    default S datatype(String value) {
        return set(SvgAttributes.DATATYPE, value);
    }

    /** RDFa: the content as a machine shall read it. Null if not set. */
    default String content() {
        return get(SvgAttributes.CONTENT);
    }

    /** RDFa: the content as a machine shall read it. */
    default S content(String value) {
        return set(SvgAttributes.CONTENT, value);
    }
}
