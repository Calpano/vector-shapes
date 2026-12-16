package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.api.Shape;
import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.value.IPaint;

import java.util.function.Function;

/** Makes SVG elements of a {@link Shape}. */
public final class SvgShapes {

    private SvgShapes() {}

    /**
     * Appends a group with a path for each layer and returns it. The shape keeps its proportions, as large as fits and in
     * the middle of the given box.
     *
     * @param paints what the colors of the layers stand for. It is never asked for null: such a layer inherits its fill,
     *               which can be set for the group
     */
    public static SvgG add(IContainer<?> to, Shape shape, double x, double y, double width, double height,
            Function<String, ? extends IPaint> paints) {
        SvgG group = to.addG();
        if (shape.width() <= 0 || shape.height() <= 0) {
            return group;
        }
        double scale = Math.min(width / shape.width(), height / shape.height());
        group.transform(t -> t.translate(x + (width - shape.width() * scale) / 2, y + (height - shape.height() * scale) / 2)
                .scale(scale));
        for (Shape.Layer layer : shape.layers()) {
            SvgPath path = group.addPath(layer.path().copy());
            if (layer.color() != null) {
                path.fill(paints.apply(layer.color()));
            }
            if (layer.opacity() != 1) {
                path.fillOpacity(layer.opacity());
            }
        }
        return group;
    }
}
