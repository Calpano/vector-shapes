package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgCircle;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgEllipse;
import com.calpano.vectorshapes.element.SvgLine;
import com.calpano.vectorshapes.element.SvgPath;
import com.calpano.vectorshapes.element.SvgPolygon;
import com.calpano.vectorshapes.element.SvgPolyline;
import com.calpano.vectorshapes.element.SvgRect;
import com.calpano.vectorshapes.element.SvgText;
import com.calpano.vectorshapes.element.SvgUse;
import com.calpano.vectorshapes.value.SvgPathData;
import com.calpano.vectorshapes.value.SvgPoints;

import java.util.function.Consumer;

/** An element that can contain shapes, text and {@code use}. */
public interface IContainsShapes<S extends IElement<S>> extends IElement<S> {

    /** Appends {@code use} and returns it. */
    default SvgUse addUse() {
        return add(new SvgUse());
    }

    /** Appends {@code use}, hands it to the consumer, and returns it. */
    default SvgUse addUse(Consumer<SvgUse> consumer) {
        return add(new SvgUse(), consumer);
    }

    /** Appends a {@code use} of an element, which must have an id already, and returns it. */
    default SvgUse addUse(SvgElement<?> target) {
        return addUse().href(target);
    }

    /** Appends {@code rect} and returns it. */
    default SvgRect addRect() {
        return add(new SvgRect());
    }

    /** Appends {@code rect}, hands it to the consumer, and returns it. */
    default SvgRect addRect(Consumer<SvgRect> consumer) {
        return add(new SvgRect(), consumer);
    }

    /** Appends a rectangle and returns it. */
    default SvgRect addRect(double x, double y, double width, double height) {
        return addRect().x(x).y(y).width(width).height(height);
    }

    /** Appends {@code circle} and returns it. */
    default SvgCircle addCircle() {
        return add(new SvgCircle());
    }

    /** Appends {@code circle}, hands it to the consumer, and returns it. */
    default SvgCircle addCircle(Consumer<SvgCircle> consumer) {
        return add(new SvgCircle(), consumer);
    }

    /** Appends a circle and returns it. */
    default SvgCircle addCircle(double cx, double cy, double r) {
        return addCircle().cx(cx).cy(cy).r(r);
    }

    /** Appends {@code ellipse} and returns it. */
    default SvgEllipse addEllipse() {
        return add(new SvgEllipse());
    }

    /** Appends {@code ellipse}, hands it to the consumer, and returns it. */
    default SvgEllipse addEllipse(Consumer<SvgEllipse> consumer) {
        return add(new SvgEllipse(), consumer);
    }

    /** Appends an ellipse and returns it. */
    default SvgEllipse addEllipse(double cx, double cy, double rx, double ry) {
        return addEllipse().cx(cx).cy(cy).rx(rx).ry(ry);
    }

    /** Appends {@code line} and returns it. */
    default SvgLine addLine() {
        return add(new SvgLine());
    }

    /** Appends {@code line}, hands it to the consumer, and returns it. */
    default SvgLine addLine(Consumer<SvgLine> consumer) {
        return add(new SvgLine(), consumer);
    }

    /** Appends a line and returns it. */
    default SvgLine addLine(double x1, double y1, double x2, double y2) {
        return addLine().x1(x1).y1(y1).x2(x2).y2(y2);
    }

    /** Appends {@code polyline} and returns it. */
    default SvgPolyline addPolyline() {
        return add(new SvgPolyline());
    }

    /** Appends {@code polyline}, hands it to the consumer, and returns it. */
    default SvgPolyline addPolyline(Consumer<SvgPolyline> consumer) {
        return add(new SvgPolyline(), consumer);
    }

    /** Appends a polyline through alternating x and y and returns it. */
    default SvgPolyline addPolyline(double... coordinates) {
        return addPolyline().points(SvgPoints.of(coordinates));
    }

    /** Appends {@code polygon} and returns it. */
    default SvgPolygon addPolygon() {
        return add(new SvgPolygon());
    }

    /** Appends {@code polygon}, hands it to the consumer, and returns it. */
    default SvgPolygon addPolygon(Consumer<SvgPolygon> consumer) {
        return add(new SvgPolygon(), consumer);
    }

    /** Appends a polygon with corners at alternating x and y and returns it. */
    default SvgPolygon addPolygon(double... coordinates) {
        return addPolygon().points(SvgPoints.of(coordinates));
    }

    /** Appends {@code path} and returns it. */
    default SvgPath addPath() {
        return add(new SvgPath());
    }

    /** Appends {@code path}, hands it to the consumer, and returns it. */
    default SvgPath addPath(Consumer<SvgPath> consumer) {
        return add(new SvgPath(), consumer);
    }

    /** Appends a path and returns it. */
    default SvgPath addPath(SvgPathData d) {
        return addPath().d(d);
    }

    /** Appends a path and returns it. Read by {@link SvgPathData#of}. */
    default SvgPath addPath(String d) throws IllegalArgumentException {
        return addPath(SvgPathData.of(d));
    }

    /** Appends {@code text} and returns it. */
    default SvgText addText() {
        return add(new SvgText());
    }

    /** Appends {@code text}, hands it to the consumer, and returns it. */
    default SvgText addText(Consumer<SvgText> consumer) {
        return add(new SvgText(), consumer);
    }

    /** Appends text at a position and returns it. */
    default SvgText addText(double x, double y, String text) {
        return addText().x(x).y(y).characters(text);
    }
}
