package com.calpano.vectorshapes.api;

import java.util.List;

/** Rewrites a path with absolute moves, lines, curves and closes only. */
final class PathSimplifier {

    private final Path result = new Path();
    /** The current point, and that of the last move. */
    private double x;
    private double y;
    private double startX;
    private double startY;
    /** The last control point of the curve before, which a smooth one of the same kind mirrors; else the current point. */
    private double controlX;
    private double controlY;

    Path simplified(Path path) {
        PathCommand.Type before = null;
        for (PathCommand command : path.commands()) {
            PathCommand.Type type = command.type();
            if (before == null && type != PathCommand.Type.MOVE) {
                throw new IllegalArgumentException("a path must start with a move");
            }
            if (before != curve(type)) {
                controlX = x;
                controlY = y;
            }
            add(type, command.relative() ? x : 0, command.relative() ? y : 0, command.arguments());
            before = curve(type);
        }
        return result;
    }

    /** What a smooth curve goes on from. */
    private static PathCommand.Type curve(PathCommand.Type type) {
        switch (type) {
            case SMOOTH_CUBIC:
                return PathCommand.Type.CUBIC;
            case SMOOTH_QUADRATIC:
                return PathCommand.Type.QUADRATIC;
            default:
                return type;
        }
    }

    private void add(PathCommand.Type type, double dx, double dy, List<Double> a) {
        switch (type) {
            case MOVE:
                result.moveTo(startX = dx + a.get(0), startY = dy + a.get(1));
                at(startX, startY);
                break;
            case LINE:
                line(dx + a.get(0), dy + a.get(1));
                break;
            case HORIZONTAL:
                line(dx + a.get(0), y);
                break;
            case VERTICAL:
                line(x, dy + a.get(0));
                break;
            case CUBIC:
                cubic(dx + a.get(0), dy + a.get(1), dx + a.get(2), dy + a.get(3), dx + a.get(4), dy + a.get(5));
                break;
            case SMOOTH_CUBIC:
                cubic(2 * x - controlX, 2 * y - controlY, dx + a.get(0), dy + a.get(1), dx + a.get(2), dy + a.get(3));
                break;
            case QUADRATIC:
                quadratic(dx + a.get(0), dy + a.get(1), dx + a.get(2), dy + a.get(3));
                break;
            case SMOOTH_QUADRATIC:
                quadratic(2 * x - controlX, 2 * y - controlY, dx + a.get(0), dy + a.get(1));
                break;
            case ARC:
                arc(a.get(0), a.get(1), Math.toRadians(a.get(2)), a.get(3) == 1, a.get(4) == 1, dx + a.get(5), dy + a.get(6));
                break;
            default:
                result.close();
                at(startX, startY);
        }
    }

    private void at(double toX, double toY) {
        x = toX;
        y = toY;
    }

    private void line(double toX, double toY) {
        result.lineTo(toX, toY);
        at(toX, toY);
    }

    private void cubic(double x1, double y1, double x2, double y2, double toX, double toY) {
        result.cubicTo(x1, y1, x2, y2, toX, toY);
        controlX = x2;
        controlY = y2;
        at(toX, toY);
    }

    private void quadratic(double x1, double y1, double toX, double toY) {
        result.quadraticTo(x1, y1, toX, toY);
        controlX = x1;
        controlY = y1;
        at(toX, toY);
    }

    /** From both ends to the center, as in the implementation notes of SVG; then a curve for each quarter or less. */
    private void arc(double rx, double ry, double rotation, boolean large, boolean sweep, double toX, double toY) {
        if (x == toX && y == toY) {
            return;
        }
        rx = Math.abs(rx);
        ry = Math.abs(ry);
        if (rx == 0 || ry == 0) {
            line(toX, toY);
            return;
        }
        double cos = Math.cos(rotation);
        double sin = Math.sin(rotation);
        // Half of the way between the ends, where the ellipse is upright and has a radius of 1.
        double hx = (cos * (x - toX) + sin * (y - toY)) / 2;
        double hy = (-sin * (x - toX) + cos * (y - toY)) / 2;
        double scale = Math.sqrt(hx * hx / (rx * rx) + hy * hy / (ry * ry));
        if (scale > 1) {
            rx *= scale;
            ry *= scale;
        }
        double ux = hx / rx;
        double uy = hy / ry;
        double square = ux * ux + uy * uy;
        double off = Math.sqrt(Math.max(0, (1 - square) / square)) * (large == sweep ? -1 : 1);
        double cx = off * uy;
        double cy = -off * ux;
        double from = Math.atan2(uy - cy, ux - cx);
        double turn = Math.atan2(-uy - cy, -ux - cx) - from;
        if (sweep && turn < 0) {
            turn += 2 * Math.PI;
        } else if (!sweep && turn > 0) {
            turn -= 2 * Math.PI;
        }
        double middleX = (x + toX) / 2 + cos * cx * rx - sin * cy * ry;
        double middleY = (y + toY) / 2 + sin * cx * rx + cos * cy * ry;
        int parts = Math.max(1, (int) Math.ceil(Math.abs(turn) / (Math.PI / 2) - 1e-9));
        double step = turn / parts;
        double reach = 4.0 / 3 * Math.tan(step / 4);
        for (int i = 0; i < parts; i++) {
            double a = from + i * step;
            double b = a + step;
            double[] p = {
                    Math.cos(a) - reach * Math.sin(a), Math.sin(a) + reach * Math.cos(a),
                    Math.cos(b) + reach * Math.sin(b), Math.sin(b) - reach * Math.cos(b),
                    Math.cos(b), Math.sin(b)};
            for (int k = 0; k < p.length; k += 2) {
                double px = p[k] * rx;
                double py = p[k + 1] * ry;
                p[k] = middleX + cos * px - sin * py;
                p[k + 1] = middleY + sin * px + cos * py;
            }
            boolean last = i == parts - 1;
            result.cubicTo(p[0], p[1], p[2], p[3], last ? toX : p[4], last ? toY : p[5]);
        }
        at(toX, toY);
    }
}
