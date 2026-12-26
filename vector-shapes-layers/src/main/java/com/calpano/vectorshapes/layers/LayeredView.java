package com.calpano.vectorshapes.layers;

import com.calpano.vectorshapes.api.Bounds;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * A picture made of {@link Layer layers}. Immutable.
 * <p>
 * This is what makes interpolation simple: the same id is the same thing, wherever it is in the picture. See
 * {@link ViewMixer}.
 */
public final class LayeredView {

    public static final LayeredView EMPTY = new LayeredView(new LinkedHashMap<>());

    private final Map<String, Layer> layers;
    /** Made when first asked for. */
    private List<String> paintOrder;

    /** @param layers by their ids; not to be changed any more */
    LayeredView(Map<String, Layer> layers) {
        this.layers = layers;
    }

    /**
     * A picture of these layers.
     *
     * @throws IllegalArgumentException if two have the same id
     */
    public static LayeredView of(Collection<Layer> layers) throws IllegalArgumentException {
        Map<String, Layer> result = new LinkedHashMap<>();
        for (Layer layer : layers) {
            putNew(result, layer);
        }
        return new LayeredView(result);
    }

    private static void putNew(Map<String, Layer> result, Layer layer) {
        if (result.put(layer.id(), layer) != null) {
            throw new IllegalArgumentException("Two layers have the id '" + layer.id() + "'");
        }
    }

    /** The layer with this id, or null. */
    public Layer layer(String id) {
        return layers.get(id);
    }

    /** All layers in the order in which they were added, as a view that cannot be changed. */
    public Collection<Layer> layers() {
        return Collections.unmodifiableCollection(layers.values());
    }

    /** The ids of all layers in the order in which they were added, as a new list. */
    public List<String> ids() {
        return new ArrayList<>(layers.keySet());
    }

    /** The ids of all layers, first those that are painted first; a list that cannot be changed. */
    public List<String> paintOrder() {
        if (paintOrder == null) {
            List<Layer> order = new ArrayList<>(layers.values());
            // a stable sort: otherwise the order is that in which they were added
            order.sort(Layer::compareStacking);
            List<String> result = new ArrayList<>(order.size());
            for (Layer layer : order) {
                result.add(layer.id());
            }
            paintOrder = Collections.unmodifiableList(result);
        }
        return paintOrder;
    }

    /** The box around the layer with this id and those inside of it; empty if there is none. */
    public Bounds bounds(String id) {
        Bounds bounds = Bounds.EMPTY;
        for (Layer layer : layers.values()) {
            if (isWithin(layer.id(), id)) {
                bounds = bounds.union(layer.bounds());
            }
        }
        return bounds;
    }

    /** Whether the layer is the one with this id, or somewhere inside of it. */
    public boolean isWithin(String id, String outerId) {
        String at = id;
        // In a mix, two layers may be in each other, if they are the other way round in the two pictures. So count
        for (int steps = layers.size(); at != null && steps >= 0; steps--) {
            if (at.equals(outerId)) {
                return true;
            }
            Layer layer = layers.get(at);
            at = layer == null ? null : layer.parentId();
        }
        return false;
    }

    /** Only the layer with this id and those inside of it. */
    public LayeredView only(String id) {
        return filtered(id, true);
    }

    /** All but the layer with this id and those inside of it. */
    public LayeredView without(String id) {
        return filtered(id, false);
    }

    private LayeredView filtered(String id, boolean within) {
        Map<String, Layer> result = new LinkedHashMap<>();
        for (Layer layer : layers.values()) {
            if (isWithin(layer.id(), id) == within) {
                result.put(layer.id(), layer);
            }
        }
        return result.size() == layers.size() ? this : new LayeredView(result);
    }

    /** The layers of both. If an id is in both, that of the other is taken. */
    public LayeredView plus(LayeredView other) {
        return with(other.layers.values());
    }

    /** With these layers, in place of those that have the same id. */
    public LayeredView with(Collection<Layer> others) {
        if (others.isEmpty()) {
            return this;
        }
        Map<String, Layer> result = new LinkedHashMap<>(layers);
        for (Layer layer : others) {
            result.put(layer.id(), layer);
        }
        return new LayeredView(result);
    }

    /**
     * With each layer changed.
     *
     * @throws IllegalArgumentException if two then have the same id
     */
    public LayeredView map(UnaryOperator<Layer> change) throws IllegalArgumentException {
        Map<String, Layer> result = new LinkedHashMap<>();
        for (Layer layer : layers.values()) {
            putNew(result, change.apply(layer));
        }
        return new LayeredView(result);
    }

    /**
     * All ids with a prefix, also where a layer is in another one of this picture. {@link Layer#emerge} stays as it is, so
     * that copies emerge from the original.
     */
    public LayeredView renamed(String prefix) {
        return map(layer -> layer.withId(prefix + layer.id(),
                layers.containsKey(layer.parentId()) ? prefix + layer.parentId() : layer.parentId()));
    }
}
