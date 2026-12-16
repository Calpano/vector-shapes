package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IProperties;

/** Elements that are not painted here but referred to from elsewhere. */
public final class SvgDefs extends SvgElement<SvgDefs>
        implements IProperties<SvgDefs>, IMarked<SvgDefs>, IContainer<SvgDefs> {

    public SvgDefs() {
        super("defs");
    }

    @Override
    SvgDefs create() {
        return new SvgDefs();
    }
}
