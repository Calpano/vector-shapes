package com.calpano.vectorshapes.mix;

import com.calpano.vectorshapes.api.Transform;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgG;
import com.calpano.vectorshapes.element.SvgNode;
import com.calpano.vectorshapes.layers.Emerge;
import com.calpano.vectorshapes.layers.Layer;
import com.calpano.vectorshapes.layers.LayeredView;
import com.calpano.vectorshapes.value.SvgTransform;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Takes a drawing apart into layers: one for each element with an id, and one for all the rest, which is painted first. And
 * puts layers together again.
 * <p>
 * Transform and opacity of a layer include those of all elements it was in. Other attributes that elements inherit, such as
 * {@code fill}, are lost.
 */
public final class SvgLayers {

    /** The id of the layer for all that is in no element with an id. */
    public static final String REST = "";

    /** Elements whose content is not painted where it is, but referred to. Ids in there make no layers. */
    private static final Set<String> RESOURCES = Set.of("defs", "clipPath", "mask", "pattern", "marker", "filter",
            "linearGradient", "radialGradient", "symbol", "font");

    /** Elements whose parts belong together, such as {@code tspan} and {@code textPath}. Ids in there make no layers. */
    private static final Set<String> TEXTS = Set.of("text", "textArea");

    private SvgLayers() {
    }

    /** All with z-index 0, and to be faded in and out. */
    public static LayeredView of(SvgElement<?> root) throws IllegalArgumentException {
        return of(root, Map.of(), Map.of());
    }

    /**
     * Takes a tree apart.
     *
     * @param root     is used up: its parts become the layers
     * @param zIndexes for some ids; others have 0
     * @param emerges  for some ids; others are faded in and out
     * @throws IllegalArgumentException if two elements have the same id
     */
    public static LayeredView of(SvgElement<?> root, Map<String, Integer> zIndexes, Map<String, Emerge> emerges)
            throws IllegalArgumentException {
        List<Layer> layers = new ArrayList<>();
        extract(root, null, zIndexes, emerges, layers);
        return LayeredView.of(layers);
    }

    /**
     * Makes a layer of the element, if it has an id or is the root, and of those in it.
     *
     * @param outer what it is in, with transform and opacity of all elements around; null for the root
     */
    private static void extract(SvgElement<?> element, Layer outer, Map<String, Integer> zIndexes,
                                Map<String, Emerge> emerges, List<Layer> layers) {
        String id = element.id();
        SvgTransform own = SvgContent.transformOf(element);
        Transform transform = own.toTransform();
        double opacity = SvgContent.opacityOf(element);
        List<Integer> stacking = List.of();
        String parentId = null;
        if (outer != null) {
            transform = outer.transform().times(transform);
            opacity *= outer.opacity();
            stacking = outer.stacking();
            parentId = outer.id().equals(REST) ? null : outer.id();
        }
        if (id != null) {
            stacking = new ArrayList<>(stacking);
            stacking.add(zIndexes.getOrDefault(id, 0));
        }
        // of an element without id, this is only to know what those in it are in
        Layer layer = new Layer(id != null ? id : parentId != null ? parentId : REST, id != null ? parentId : null, stacking,
                transform, opacity, new SvgContent(element), null, id == null ? null : emerges.get(id));
        boolean isLayer = id != null || outer == null;
        if (isLayer) {
            // before those inside of it
            layers.add(layer);
        }
        for (SvgNode node : new ArrayList<>(element.children())) {
            if (node instanceof SvgElement<?> child && !RESOURCES.contains(child.tag())
                    && !TEXTS.contains(element.tag())) {
                extract(child, layer, zIndexes, emerges, layers);
            }
        }
        if (isLayer) {
            element.detach();
            element.unset(SvgAttributes.ID).unset(SvgAttributes.OPACITY);
            if (SvgContent.hasRef(own)) {
                SvgTransform ref = own.copy();
                ref.steps().removeIf(step -> !step.function().equals("ref"));
                element.set(SvgAttributes.TRANSFORM, ref);
            } else {
                element.unset(SvgAttributes.TRANSFORM);
            }
        }
    }

    /**
     * A layer as a new element, with id, transform and opacity.
     *
     * @throws IllegalArgumentException if the content is no {@link SvgContent}
     */
    public static SvgElement<?> element(Layer layer) throws IllegalArgumentException {
        if (!(layer.content() instanceof SvgContent content)) {
            throw new IllegalArgumentException("Not SVG: layer '" + layer.id() + "'");
        }
        SvgElement<?> element = content.element().copy();
        if (!layer.id().equals(REST)) {
            element.set(SvgAttributes.ID, layer.id());
        }
        if (!layer.transform().isNone()) {
            SvgTransform transform = SvgTransform.of(layer.transform());
            SvgTransform own = SvgContent.transformOf(element);
            // only ref(svg) is still there
            transform.steps().addAll(own.steps());
            element.set(SvgAttributes.TRANSFORM, transform);
        }
        if (layer.opacity() != 1) {
            element.set(SvgAttributes.OPACITY, layer.opacity());
        }
        return element;
    }

    /**
     * The whole picture as one element.
     *
     * @throws IllegalArgumentException if a content is no {@link SvgContent}
     */
    public static SvgG draw(LayeredView view) throws IllegalArgumentException {
        SvgG g = new SvgG();
        for (String id : view.paintOrder()) {
            g.add(element(view.layer(id)));
        }
        return g;
    }
}
