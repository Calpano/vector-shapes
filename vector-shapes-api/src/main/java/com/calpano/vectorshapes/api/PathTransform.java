package com.calpano.vectorshapes.api;

import com.calpano.vectorshapes.api.PathCommand.Type;

import java.util.ArrayList;
import java.util.List;

/** Moves every point of a path by a matrix, keeping the kinds of commands where the matrix allows. */
final class PathTransform {

    private final Affine affine;
    /** Whether horizontal lines stay horizontal and vertical ones vertical. */
    private final boolean straight;
    /** The current point and that of the last move, before the matrix. */
    private double x;
    private double y;
    private double startX;
    private double startY;

    PathTransform(Affine affine) {
        this.affine = affine;
        this.straight = affine.b() == 0 && affine.c() == 0;
    }

    Path of(Path path) throws IllegalArgumentException {
        Path result = new Path();
        boolean first = true;
        for (PathCommand command : path.commands()) {
            boolean relative = command.relative() && !first;
            result.commands().add(transformed(command, relative));
            advance(command, relative ? x : 0, relative ? y : 0);
            first = false;
        }
        return result;
    }

    private PathCommand transformed(PathCommand command, boolean relative) {
        List<Double> a = command.arguments();
        List<Double> out = new ArrayList<>();
        switch (command.type()) {
            case HORIZONTAL:
                if (straight) {
                    out.add(affine.a() * a.get(0) + (relative ? 0 : affine.e()));
                    return new PathCommand(Type.HORIZONTAL, command.relative(), out);
                }
                point(out, a.get(0), relative ? 0 : y, relative);
                return new PathCommand(Type.LINE, command.relative(), out);
            case VERTICAL:
                if (straight) {
                    out.add(affine.d() * a.get(0) + (relative ? 0 : affine.f()));
                    return new PathCommand(Type.VERTICAL, command.relative(), out);
                }
                point(out, relative ? 0 : x, a.get(0), relative);
                return new PathCommand(Type.LINE, command.relative(), out);
            case ARC:
                arc(out, a);
                point(out, a.get(5), a.get(6), relative);
                return new PathCommand(Type.ARC, command.relative(), out);
            default:
                for (int i = 0; i < a.size(); i += 2) {
                    point(out, a.get(i), a.get(i + 1), relative);
                }
                return new PathCommand(command.type(), command.relative(), out);
        }
    }

    /** A point, or with relative a difference of points, which the shift does not change. */
    private void point(List<Double> out, double px, double py, boolean relative) {
        double shift = relative ? 0 : 1;
        out.add(affine.a() * px + affine.c() * py + shift * affine.e());
        out.add(affine.b() * px + affine.d() * py + shift * affine.f());
    }

    /**
     * The radii, rotation and flags of the arc's ellipse after the matrix. The ellipse is the unit circle after
     * {@code N = L R(rotation) diag(rx, ry)}, with L the matrix without its shift; its new axes are the singular vectors
     * of N. The new rx is the axis nearer to where the old x-axis of the ellipse goes, and the new rotation the one
     * nearest to the old, so that the identity keeps the arc as it is. A mirroring matrix turns the sweep around.
     */
    private void arc(List<Double> out, List<Double> a) {
        double rx = Math.abs(a.get(0));
        double ry = Math.abs(a.get(1));
        double phi = Math.toRadians(a.get(2));
        double cos = Math.cos(phi);
        double sin = Math.sin(phi);
        double p = (affine.a() * cos + affine.c() * sin) * rx;
        double r = (affine.b() * cos + affine.d() * sin) * rx;
        double q = (-affine.a() * sin + affine.c() * cos) * ry;
        double s = (-affine.b() * sin + affine.d() * cos) * ry;
        double big = p * p + q * q;
        double mixed = p * r + q * s;
        double small = r * r + s * s;
        double mean = (big + small) / 2;
        double spread = Math.hypot((big - small) / 2, mixed);
        double major = Math.sqrt(mean + spread);
        double minor = Math.sqrt(Math.max(0, mean - spread));
        double xAxis = Math.atan2(r, p);
        double newRx;
        double newRy;
        double rotation;
        if (spread <= 1e-12 * mean) {
            newRx = major;
            newRy = major;
            rotation = xAxis;
        } else {
            double majorAxis = Math.atan2(2 * mixed, big - small) / 2;
            boolean majorIsX = Math.abs(Math.cos(majorAxis - xAxis)) >= Math.sqrt(0.5);
            double axis = majorIsX ? majorAxis : majorAxis + Math.PI / 2;
            newRx = majorIsX ? major : minor;
            newRy = majorIsX ? minor : major;
            rotation = xAxis + halfTurnRemainder(axis - xAxis);
        }
        boolean mirrors = affine.a() * affine.d() - affine.b() * affine.c() < 0;
        out.add(newRx);
        out.add(newRy);
        out.add(a.get(2) + fullTurnRemainder(Math.toDegrees(rotation) - a.get(2)));
        out.add(a.get(3));
        out.add(mirrors ? 1 - a.get(4) : a.get(4));
    }

    /** The angle plus a multiple of a half turn that lies from -90 to 90 degrees. */
    private static double halfTurnRemainder(double angle) {
        double result = angle - Math.PI * Math.floor(angle / Math.PI);
        return result > Math.PI / 2 ? result - Math.PI : result;
    }

    /** The angle in degrees plus a multiple of 360 that lies from -180 to 180. */
    private static double fullTurnRemainder(double degrees) {
        double result = degrees - 360 * Math.floor(degrees / 360);
        return result > 180 ? result - 360 : result;
    }

    /** Keeps the current point and that of the last move, before the matrix. */
    private void advance(PathCommand command, double dx, double dy) {
        List<Double> a = command.arguments();
        switch (command.type()) {
            case MOVE:
                startX = dx + a.get(0);
                startY = dy + a.get(1);
                x = startX;
                y = startY;
                break;
            case HORIZONTAL:
                x = dx + a.get(0);
                break;
            case VERTICAL:
                y = dy + a.get(0);
                break;
            case CLOSE:
                x = startX;
                y = startY;
                break;
            default:
                x = dx + a.get(a.size() - 2);
                y = dy + a.get(a.size() - 1);
        }
    }
}
