package com.calpano.vectorshapes.api;

/** A position, or the way between two. */
public record Point(double x, double y) {

    public static final Point ZERO = new Point(0, 0);

    public Point plus(Point o) {
        return new Point(x + o.x, y + o.y);
    }

    public Point minus(Point o) {
        return new Point(x - o.x, y - o.y);
    }

    public Point times(double factor) {
        return new Point(x * factor, y * factor);
    }

    public double length() {
        return Math.sqrt(x * x + y * y);
    }

    public double distance(Point o) {
        return minus(o).length();
    }

    /** Where the matrix takes this point. */
    public Point through(Affine affine) {
        return new Point(affine.x(x, y), affine.y(x, y));
    }

    /** The point that the matrix takes here; {@link #ZERO} if the matrix flattens everything. */
    public Point backThrough(Affine m) {
        double determinant = m.a() * m.d() - m.b() * m.c();
        if (determinant == 0) {
            return ZERO;
        }
        double dx = x - m.e();
        double dy = y - m.f();
        return new Point((m.d() * dx - m.c() * dy) / determinant, (m.a() * dy - m.b() * dx) / determinant);
    }
}
