package com.calpano.vectorshapes.api;

import java.util.List;

/** Walks a path and collects its box: the ends of each piece, and the control points or the extremes of curves. */
final class PathBounds {

    private final Affine affine;
    private final Path.Curves curves;
    private final Path.Arcs arcs;
    private Bounds bounds = Bounds.EMPTY;
    /** The current point, and that of the last move. */
    private double x;
    private double y;
    private double startX;
    private double startY;
    /** The last control point of the curve before, which a smooth one of the same kind mirrors; else the current point. */
    private double controlX;
    private double controlY;

    PathBounds(Affine affine, Path.Curves curves, Path.Arcs arcs) {
        this.affine = affine;
        this.curves = curves;
        this.arcs = arcs;
    }

    Bounds of(Path path) {
        PathCommand.Type before = null;
        for (PathCommand command : path.commands()) {
            PathCommand.Type type = command.type();
            if (before == null && type != PathCommand.Type.MOVE) {
                return Bounds.EMPTY;
            }
            if (before != curve(type)) {
                controlX = x;
                controlY = y;
            }
            add(type, command.relative() ? x : 0, command.relative() ? y : 0, command.arguments());
            before = curve(type);
        }
        return bounds;
    }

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
                startX = dx + a.get(0);
                startY = dy + a.get(1);
                at(startX, startY);
                break;
            case LINE:
                at(dx + a.get(0), dy + a.get(1));
                break;
            case HORIZONTAL:
                at(dx + a.get(0), y);
                break;
            case VERTICAL:
                at(x, dy + a.get(0));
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
                at(startX, startY);
        }
    }

    /** Moves to the point, which the box then holds. */
    private void at(double toX, double toY) {
        x = toX;
        y = toY;
        point(toX, toY);
    }

    private void point(double px, double py) {
        bounds = bounds.with(affine.x(px, py), affine.y(px, py));
    }

    private void cubic(double x1, double y1, double x2, double y2, double toX, double toY) {
        if (curves == Path.Curves.CONTROL_POINTS) {
            point(x1, y1);
            point(x2, y2);
        } else {
            // A curve after the matrix is the curve of the control points after it, so its extremes are found there.
            double[] xs = {affine.x(x, y), affine.x(x1, y1), affine.x(x2, y2), affine.x(toX, toY)};
            double[] ys = {affine.y(x, y), affine.y(x1, y1), affine.y(x2, y2), affine.y(toX, toY)};
            for (double t : cubicExtremes(xs)) {
                bounds = bounds.with(cubic(xs, t), cubic(ys, t));
            }
            for (double t : cubicExtremes(ys)) {
                bounds = bounds.with(cubic(xs, t), cubic(ys, t));
            }
        }
        controlX = x2;
        controlY = y2;
        at(toX, toY);
    }

    private void quadratic(double x1, double y1, double toX, double toY) {
        if (curves == Path.Curves.CONTROL_POINTS) {
            point(x1, y1);
        } else {
            double[] xs = {affine.x(x, y), affine.x(x1, y1), affine.x(toX, toY)};
            double[] ys = {affine.y(x, y), affine.y(x1, y1), affine.y(toX, toY)};
            for (double[] p : new double[][] {xs, ys}) {
                double divisor = p[0] - 2 * p[1] + p[2];
                if (divisor != 0) {
                    double t = (p[0] - p[1]) / divisor;
                    if (t > 0 && t < 1) {
                        bounds = bounds.with(quadratic(xs, t), quadratic(ys, t));
                    }
                }
            }
        }
        controlX = x1;
        controlY = y1;
        at(toX, toY);
    }

    private static double cubic(double[] p, double t) {
        double s = 1 - t;
        return s * s * s * p[0] + 3 * s * s * t * p[1] + 3 * s * t * t * p[2] + t * t * t * p[3];
    }

    private static double quadratic(double[] p, double t) {
        double s = 1 - t;
        return s * s * p[0] + 2 * s * t * p[1] + t * t * p[2];
    }

    /** Where the derivative is 0 between the ends: the roots of {@code A t² + B t + C}. */
    private static double[] cubicExtremes(double[] p) {
        double a = p[3] - 3 * p[2] + 3 * p[1] - p[0];
        double b = 2 * (p[2] - 2 * p[1] + p[0]);
        double c = p[1] - p[0];
        if (Math.abs(a) < 1e-12) {
            return b == 0 ? new double[0] : within(-c / b);
        }
        double discriminant = b * b - 4 * a * c;
        if (discriminant < 0) {
            return new double[0];
        }
        double root = Math.sqrt(discriminant);
        double[] one = within((-b + root) / (2 * a));
        double[] two = within((-b - root) / (2 * a));
        double[] both = new double[one.length + two.length];
        System.arraycopy(one, 0, both, 0, one.length);
        System.arraycopy(two, 0, both, one.length, two.length);
        return both;
    }

    private static double[] within(double t) {
        return t > 0 && t < 1 ? new double[] {t} : new double[0];
    }

    /**
     * From both ends to the center, as in the implementation notes of SVG. After the matrix the ellipse is
     * {@code center + U cos θ + V sin θ}; x is greatest or least where {@code tan θ = Vx / Ux}, y likewise.
     */
    private void arc(double rx, double ry, double rotation, boolean large, boolean sweep, double toX, double toY) {
        if (x == toX && y == toY) {
            return;
        }
        rx = Math.abs(rx);
        ry = Math.abs(ry);
        if (rx == 0 || ry == 0 || arcs == Path.Arcs.END_POINTS) {
            at(toX, toY);
            return;
        }
        double cos = Math.cos(rotation);
        double sin = Math.sin(rotation);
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
        double centerX = cos * rx * cx - sin * ry * cy + (x + toX) / 2;
        double centerY = sin * rx * cx + cos * ry * cy + (y + toY) / 2;
        double localUx = rx * cos;
        double localUy = rx * sin;
        double localVx = -ry * sin;
        double localVy = ry * cos;
        double uX = affine.a() * localUx + affine.c() * localUy;
        double uY = affine.b() * localUx + affine.d() * localUy;
        double vX = affine.a() * localVx + affine.c() * localVy;
        double vY = affine.b() * localVx + affine.d() * localVy;
        for (double angle : new double[] {Math.atan2(vX, uX), Math.atan2(vY, uY)}) {
            for (double theta : new double[] {angle, angle + Math.PI}) {
                if (swept(from, turn, theta)) {
                    double px = centerX + localUx * Math.cos(theta) + localVx * Math.sin(theta);
                    double py = centerY + localUy * Math.cos(theta) + localVy * Math.sin(theta);
                    point(px, py);
                }
            }
        }
        at(toX, toY);
    }

    /** If the arc from the angle, turning by the other, passes theta. */
    private static boolean swept(double from, double turn, double theta) {
        double full = 2 * Math.PI;
        double along = turn >= 0 ? theta - from : from - theta;
        along = ((along % full) + full) % full;
        return along <= Math.abs(turn);
    }
}
