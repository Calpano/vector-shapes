package com.calpano.vectorshapes.element;

/** Character data, unescaped. */
public final class SvgCharacters extends SvgNode {

    private String characters;

    public SvgCharacters(String characters) {
        this.characters = characters;
    }

    public String characters() {
        return characters;
    }

    public SvgCharacters characters(String value) {
        characters = value;
        return this;
    }

    @Override
    public SvgCharacters copy() {
        return new SvgCharacters(characters);
    }
}
