package com.calpano.vectorshapes.layers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Interpolates between pictures.
 * <p>
 * One of the two is the <i>base</i>. What cannot be mixed comes from there. A layer that is only in one of them is faded,
 * or {@link Emerge emerges} from a layer in the other. A layer that is the same instance in both stays that instance.
 */
public final class ViewMixer {

    /** What is only in one picture and fainter than this is left out. */
    public static final double INVISIBLE = 1e-3;

    private ViewMixer() {
    }

    /**
     * Mixes several pictures.
     *
     * @param weights one for each view; together 1. The view with the greatest one is the base
     * @throws IllegalArgumentException if there is no view, or not one weight for each
     */
    public static LayeredView mix(List<LayeredView> views, double[] weights) throws IllegalArgumentException {
        if (views.isEmpty() || views.size() != weights.length) {
            throw new IllegalArgumentException(views.size() + " views, but " + weights.length + " weights");
        }
        int nearest = 0;
        for (int i = 1; i < weights.length; i++) {
            if (weights[i] > weights[nearest]) {
                nearest = i;
            }
        }
        LayeredView mixed = null;
        double sum = 0;
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] <= 1e-10) {
                continue;
            }
            sum += weights[i];
            double part = weights[i] / sum;
            if (mixed == null) {
                mixed = views.get(i);
            } else if (i == nearest) {
                mixed = mix(views.get(i), mixed, 1 - part);
            } else {
                mixed = mix(mixed, views.get(i), part);
            }
        }
        return mixed == null ? views.get(nearest) : mixed;
    }

    /**
     * Mixes two pictures.
     *
     * @param t how much of the other there is, from 0 to 1
     * @return the base itself if nothing changes
     */
    public static LayeredView mix(LayeredView base, LayeredView other, double t) {
        if (base == other || t == 0) {
            return base;
        }
        Map<String, Layer> result = new LinkedHashMap<>();
        boolean changed = false;
        for (Layer layer : base.layers()) {
            Layer counterpart = counterpart(layer, other);
            Layer mixed = counterpart != null ? layer.mix(counterpart, t) : faded(layer, 1 - t);
            changed |= mixed != layer;
            put(result, mixed);
        }
        for (Layer layer : other.layers()) {
            if (base.layer(layer.id()) == null) {
                Layer counterpart = counterpart(layer, base);
                changed = true;
                put(result, counterpart != null ? counterpart.mix(layer, t) : faded(layer, t));
            }
        }
        return changed ? new LayeredView(result) : base;
    }

    private static void put(Map<String, Layer> result, Layer layer) {
        if (layer != null) {
            result.put(layer.id(), layer);
        }
    }

    /** The same layer in another view; if it is not there, how it would emerge there; else null. */
    private static Layer counterpart(Layer layer, LayeredView view) {
        Layer same = view.layer(layer.id());
        if (same != null || layer.emerge() == null) {
            return same;
        }
        Layer origin = view.layer(layer.emerge().from());
        return origin == null ? null : layer.emergingFrom(origin);
    }

    /** Null if that is invisible. */
    private static Layer faded(Layer layer, double factor) {
        return layer.opacity() * factor > INVISIBLE ? layer.faded(factor) : null;
    }
}
