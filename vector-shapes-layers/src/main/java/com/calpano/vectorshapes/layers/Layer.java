package com.calpano.vectorshapes.layers;

import com.calpano.vectorshapes.api.Affine;
import com.calpano.vectorshapes.api.Bounds;
import com.calpano.vectorshapes.api.Point;
import com.calpano.vectorshapes.api.Transform;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A part of a picture that can move on its own. Immutable; methods that change something give a new one.
 *
 * @param id        the same id is the same thing in every picture
 * @param parentId  the id of the layer it is in, or null. This is for {@link LayeredView#isWithin} only: transform and
 *                  opacity do not depend on the parent
 * @param stacking  the z-index of each layer it is in, from the outermost to its own
 * @param transform from its own coordinates to those of the picture
 * @param opacity   from 0 to 1
 * @param anchor    where it is held while it is dragged, for instance, in coordinates of the picture; or null. It is only
 *                  noted here, and has no effect on mixing
 * @param emerge    where it comes from in a picture that does not have it; if null, it is faded
 */
public record Layer(String id, String parentId, List<Integer> stacking, Transform transform, double opacity,
                    ILayerContent content, Point anchor, Emerge emerge) {

    public Layer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(transform);
        Objects.requireNonNull(content);
        stacking = List.copyOf(stacking);
    }

    /** In no other layer, with z-index 0, and fully visible. */
    public Layer(String id, Transform transform, ILayerContent content) {
        this(id, null, List.of(0), transform, 1, content, null, null);
    }

    public Layer withId(String newId, String newParentId) {
        return new Layer(newId, newParentId, stacking, transform, opacity, content, anchor, emerge);
    }

    public Layer withStacking(List<Integer> newStacking) {
        return new Layer(id, parentId, newStacking, transform, opacity, content, anchor, emerge);
    }

    public Layer withTransform(Transform newTransform) {
        return new Layer(id, parentId, stacking, newTransform, opacity, content, anchor, emerge);
    }

    public Layer withOpacity(double newOpacity) {
        return new Layer(id, parentId, stacking, transform, newOpacity, content, anchor, emerge);
    }

    public Layer withContent(ILayerContent newContent) {
        return new Layer(id, parentId, stacking, transform, opacity, newContent, anchor, emerge);
    }

    public Layer withAnchor(Point newAnchor) {
        return new Layer(id, parentId, stacking, transform, opacity, content, newAnchor, emerge);
    }

    public Layer withEmerge(Emerge newEmerge) {
        return new Layer(id, parentId, stacking, transform, opacity, content, anchor, newEmerge);
    }

    /** From its own coordinates to those of the picture. */
    public Affine affine() {
        return transform.affine();
    }

    /** The box around its content, in coordinates of the picture. */
    public Bounds bounds() {
        return content.bounds(affine());
    }

    /** Moved in the picture. */
    public Layer moved(Point by) {
        return withTransform(Transform.NONE.translate(by.x(), by.y()).times(transform));
    }

    /** In front of all layers with a lower index, whatever they are in. */
    public Layer raised(int zIndex) {
        List<Integer> raised = new ArrayList<>();
        raised.add(zIndex);
        raised.addAll(stacking);
        return withStacking(raised);
    }

    /** The same, but fainter. */
    public Layer faded(double factor) {
        return factor == 1 ? this : withOpacity(opacity * factor);
    }

    /**
     * Something between this layer and another one. All but transform, opacity and content comes from this one, the base.
     *
     * @param t how much of the other there is, from 0 to 1
     * @return this same instance if nothing changes
     */
    public Layer mix(Layer other, double t) {
        if (other == this || t == 0) {
            return this;
        }
        Transform mixedTransform = transform.mix(other.transform, t);
        double mixedOpacity = opacity + (other.opacity - opacity) * t;
        ILayerContent mixedContent = content == other.content ? content : content.mix(other.content, t);
        if (mixedTransform == transform && mixedOpacity == opacity && mixedContent == content) {
            return this;
        }
        return new Layer(id, parentId, stacking, mixedTransform, mixedOpacity, mixedContent, anchor, emerge);
    }

    /** What it looks like in the moment in which it emerges from another one. */
    Layer emergingFrom(Layer origin) {
        return emerge.isWhole() ? withTransform(origin.transform)
                : withTransform(origin.transform.scale(0)).withOpacity(0);
    }

    /**
     * Which one is painted first. Of a layer and one inside of it, the inner one is painted later, unless its z-index is
     * negative.
     */
    static int compareStacking(Layer a, Layer b) {
        List<Integer> s = a.stacking;
        List<Integer> t = b.stacking;
        int common = Math.min(s.size(), t.size());
        for (int i = 0; i < common; i++) {
            int order = Integer.compare(s.get(i), t.get(i));
            if (order != 0) {
                return order;
            }
        }
        if (s.size() == t.size()) {
            return 0;
        }
        if (s.size() > t.size()) {
            return s.get(common) >= 0 ? 1 : -1;
        }
        return t.get(common) >= 0 ? -1 : 1;
    }
}
