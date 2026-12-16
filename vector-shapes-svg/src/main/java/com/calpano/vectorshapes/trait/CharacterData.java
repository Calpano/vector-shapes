package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgCharacters;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgNode;

import java.util.List;

/** Reads character data. */
final class CharacterData {

    private CharacterData() {
    }

    static String read(List<SvgNode> nodes) {
        StringBuilder b = new StringBuilder();
        for (SvgNode node : nodes) {
            if (node instanceof SvgCharacters text) {
                b.append(text.characters());
            } else if (node instanceof SvgElement<?> element) {
                b.append(read(element.children()));
            }
        }
        return b.toString();
    }
}
