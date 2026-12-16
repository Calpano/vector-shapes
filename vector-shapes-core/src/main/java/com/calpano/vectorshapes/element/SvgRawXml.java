package com.calpano.vectorshapes.element;

/** XML of other vocabularies, such as RDF in {@code metadata}. Written as it is: neither checked nor escaped. */
public final class SvgRawXml extends SvgNode {

    private final String xml;

    public SvgRawXml(String xml) {
        this.xml = xml;
    }

    public String xml() {
        return xml;
    }

    @Override
    public SvgRawXml copy() {
        return new SvgRawXml(xml);
    }
}
