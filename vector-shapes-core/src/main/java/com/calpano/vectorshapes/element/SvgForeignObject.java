package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IPositioned;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.ISized;
import com.calpano.vectorshapes.trait.ITransformable;

import java.util.function.Consumer;

/** Content in another XML vocabulary, added as {@link SvgRawXml}, or a nested drawing. */
public final class SvgForeignObject extends SvgElement<SvgForeignObject>
        implements IExternal<SvgForeignObject>, IFocusable<SvgForeignObject>, IConditional<SvgForeignObject>, ITransformable<SvgForeignObject>, ILinking<SvgForeignObject>, IProperties<SvgForeignObject>, IEffects<SvgForeignObject>, IPositioned<SvgForeignObject>, ISized<SvgForeignObject>, IDescribed<SvgForeignObject> {

    public SvgForeignObject() {
        super("foreignObject");
    }

    @Override
    SvgForeignObject create() {
        return new SvgForeignObject();
    }

    /** Appends {@code svg} and returns it. */
    public SvgRoot addSvg() {
        return add(new SvgRoot());
    }

    /** Appends {@code svg}, hands it to the consumer, and returns it. */
    public SvgRoot addSvg(Consumer<SvgRoot> consumer) {
        return add(new SvgRoot(), consumer);
    }
}
