package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgCharacters;
import com.calpano.vectorshapes.element.SvgNode;

import java.util.List;

/** An element that contains character data. */
public interface ICharacterContent<S extends IElement<S>> extends IElement<S> {

    /** All character data here and below, in one string. */
    default String characters() {
        return CharacterData.read(children());
    }

    /** The child nodes. */
    List<SvgNode> children();

    /** Detaches all children. */
    S clear();

    /** Replaces all children by this text. */
    default S characters(String text) {
        clear();
        addCharacters(text);
        return self();
    }

    /** Appends text and returns its node. */
    default SvgCharacters addCharacters(String text) {
        return add(new SvgCharacters(text));
    }
}
