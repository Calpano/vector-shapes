package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IColorInterpolationFilters;
import com.calpano.vectorshapes.trait.IDocumented;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IRegion;
import com.calpano.vectorshapes.value.IColor;
import com.calpano.vectorshapes.value.Keywords.Units;

import java.util.function.Consumer;

/** Steps that change the pixels of the elements that refer to it by {@code filter}. The last step's image is the result. Its region reaches 10% beyond the element if not set. */
public final class SvgFilter extends SvgElement<SvgFilter>
        implements IExternal<SvgFilter>, IRegion<SvgFilter>, IColorInterpolationFilters<SvgFilter>, IDocumented<SvgFilter>, IAttributeAnimatable<SvgFilter> {

    public SvgFilter() {
        super("filter");
    }

    @Override
    SvgFilter create() {
        return new SvgFilter();
    }

    /** What the coordinates of the region refer to. The element's box if not set. Null if not set. */
    public Units filterUnits() {
        return get(SvgAttributes.FILTER_UNITS);
    }

    /** What the coordinates of the region refer to. The element's box if not set. */
    public SvgFilter filterUnits(Units value) {
        return set(SvgAttributes.FILTER_UNITS, value);
    }

    /** What the coordinates and lengths of the steps refer to. User space if not set. Null if not set. */
    public Units primitiveUnits() {
        return get(SvgAttributes.PRIMITIVE_UNITS);
    }

    /** What the coordinates and lengths of the steps refer to. User space if not set. */
    public SvgFilter primitiveUnits(Units value) {
        return set(SvgAttributes.PRIMITIVE_UNITS, value);
    }

    /** Appends {@code feBlend} and returns it. */
    public SvgFeBlend addFeBlend() {
        return add(new SvgFeBlend());
    }

    /** Appends {@code feBlend}, hands it to the consumer, and returns it. */
    public SvgFeBlend addFeBlend(Consumer<SvgFeBlend> consumer) {
        return add(new SvgFeBlend(), consumer);
    }

    /** Appends {@code feColorMatrix} and returns it. */
    public SvgFeColorMatrix addFeColorMatrix() {
        return add(new SvgFeColorMatrix());
    }

    /** Appends {@code feColorMatrix}, hands it to the consumer, and returns it. */
    public SvgFeColorMatrix addFeColorMatrix(Consumer<SvgFeColorMatrix> consumer) {
        return add(new SvgFeColorMatrix(), consumer);
    }

    /** Appends {@code feComponentTransfer} and returns it. */
    public SvgFeComponentTransfer addFeComponentTransfer() {
        return add(new SvgFeComponentTransfer());
    }

    /** Appends {@code feComponentTransfer}, hands it to the consumer, and returns it. */
    public SvgFeComponentTransfer addFeComponentTransfer(Consumer<SvgFeComponentTransfer> consumer) {
        return add(new SvgFeComponentTransfer(), consumer);
    }

    /** Appends {@code feComposite} and returns it. */
    public SvgFeComposite addFeComposite() {
        return add(new SvgFeComposite());
    }

    /** Appends {@code feComposite}, hands it to the consumer, and returns it. */
    public SvgFeComposite addFeComposite(Consumer<SvgFeComposite> consumer) {
        return add(new SvgFeComposite(), consumer);
    }

    /** Appends {@code feConvolveMatrix} and returns it. */
    public SvgFeConvolveMatrix addFeConvolveMatrix() {
        return add(new SvgFeConvolveMatrix());
    }

    /** Appends {@code feConvolveMatrix}, hands it to the consumer, and returns it. */
    public SvgFeConvolveMatrix addFeConvolveMatrix(Consumer<SvgFeConvolveMatrix> consumer) {
        return add(new SvgFeConvolveMatrix(), consumer);
    }

    /** Appends {@code feDiffuseLighting} and returns it. */
    public SvgFeDiffuseLighting addFeDiffuseLighting() {
        return add(new SvgFeDiffuseLighting());
    }

    /** Appends {@code feDiffuseLighting}, hands it to the consumer, and returns it. */
    public SvgFeDiffuseLighting addFeDiffuseLighting(Consumer<SvgFeDiffuseLighting> consumer) {
        return add(new SvgFeDiffuseLighting(), consumer);
    }

    /** Appends {@code feDisplacementMap} and returns it. */
    public SvgFeDisplacementMap addFeDisplacementMap() {
        return add(new SvgFeDisplacementMap());
    }

    /** Appends {@code feDisplacementMap}, hands it to the consumer, and returns it. */
    public SvgFeDisplacementMap addFeDisplacementMap(Consumer<SvgFeDisplacementMap> consumer) {
        return add(new SvgFeDisplacementMap(), consumer);
    }

    /** Appends {@code feDropShadow} and returns it. */
    public SvgFeDropShadow addFeDropShadow() {
        return add(new SvgFeDropShadow());
    }

    /** Appends {@code feDropShadow}, hands it to the consumer, and returns it. */
    public SvgFeDropShadow addFeDropShadow(Consumer<SvgFeDropShadow> consumer) {
        return add(new SvgFeDropShadow(), consumer);
    }

    /** Appends {@code feFlood} and returns it. */
    public SvgFeFlood addFeFlood() {
        return add(new SvgFeFlood());
    }

    /** Appends {@code feFlood}, hands it to the consumer, and returns it. */
    public SvgFeFlood addFeFlood(Consumer<SvgFeFlood> consumer) {
        return add(new SvgFeFlood(), consumer);
    }

    /** Appends {@code feGaussianBlur} and returns it. */
    public SvgFeGaussianBlur addFeGaussianBlur() {
        return add(new SvgFeGaussianBlur());
    }

    /** Appends {@code feGaussianBlur}, hands it to the consumer, and returns it. */
    public SvgFeGaussianBlur addFeGaussianBlur(Consumer<SvgFeGaussianBlur> consumer) {
        return add(new SvgFeGaussianBlur(), consumer);
    }

    /** Appends {@code feImage} and returns it. */
    public SvgFeImage addFeImage() {
        return add(new SvgFeImage());
    }

    /** Appends {@code feImage}, hands it to the consumer, and returns it. */
    public SvgFeImage addFeImage(Consumer<SvgFeImage> consumer) {
        return add(new SvgFeImage(), consumer);
    }

    /** Appends {@code feMerge} and returns it. */
    public SvgFeMerge addFeMerge() {
        return add(new SvgFeMerge());
    }

    /** Appends {@code feMerge}, hands it to the consumer, and returns it. */
    public SvgFeMerge addFeMerge(Consumer<SvgFeMerge> consumer) {
        return add(new SvgFeMerge(), consumer);
    }

    /** Appends {@code feMorphology} and returns it. */
    public SvgFeMorphology addFeMorphology() {
        return add(new SvgFeMorphology());
    }

    /** Appends {@code feMorphology}, hands it to the consumer, and returns it. */
    public SvgFeMorphology addFeMorphology(Consumer<SvgFeMorphology> consumer) {
        return add(new SvgFeMorphology(), consumer);
    }

    /** Appends {@code feOffset} and returns it. */
    public SvgFeOffset addFeOffset() {
        return add(new SvgFeOffset());
    }

    /** Appends {@code feOffset}, hands it to the consumer, and returns it. */
    public SvgFeOffset addFeOffset(Consumer<SvgFeOffset> consumer) {
        return add(new SvgFeOffset(), consumer);
    }

    /** Appends {@code feSpecularLighting} and returns it. */
    public SvgFeSpecularLighting addFeSpecularLighting() {
        return add(new SvgFeSpecularLighting());
    }

    /** Appends {@code feSpecularLighting}, hands it to the consumer, and returns it. */
    public SvgFeSpecularLighting addFeSpecularLighting(Consumer<SvgFeSpecularLighting> consumer) {
        return add(new SvgFeSpecularLighting(), consumer);
    }

    /** Appends {@code feTile} and returns it. */
    public SvgFeTile addFeTile() {
        return add(new SvgFeTile());
    }

    /** Appends {@code feTile}, hands it to the consumer, and returns it. */
    public SvgFeTile addFeTile(Consumer<SvgFeTile> consumer) {
        return add(new SvgFeTile(), consumer);
    }

    /** Appends {@code feTurbulence} and returns it. */
    public SvgFeTurbulence addFeTurbulence() {
        return add(new SvgFeTurbulence());
    }

    /** Appends {@code feTurbulence}, hands it to the consumer, and returns it. */
    public SvgFeTurbulence addFeTurbulence(Consumer<SvgFeTurbulence> consumer) {
        return add(new SvgFeTurbulence(), consumer);
    }

    /** Appends a blur and returns it. */
    public SvgFeGaussianBlur addFeGaussianBlur(double stdDeviation) {
        return addFeGaussianBlur().stdDeviation(stdDeviation);
    }

    /** Appends a shift and returns it. */
    public SvgFeOffset addFeOffset(double dx, double dy) {
        return addFeOffset().dx(dx).dy(dy);
    }

    /** Appends an image of one color and returns it. */
    public SvgFeFlood addFeFlood(IColor color) {
        return addFeFlood().floodColor(color);
    }

    /** Appends an image of one color and returns it. */
    public SvgFeFlood addFeFlood(String color) {
        return addFeFlood().floodColor(color);
    }

    /** Appends a shadow with the image on top and returns it. */
    public SvgFeDropShadow addFeDropShadow(double dx, double dy, double stdDeviation) {
        return addFeDropShadow().dx(dx).dy(dy).stdDeviation(stdDeviation);
    }
}
