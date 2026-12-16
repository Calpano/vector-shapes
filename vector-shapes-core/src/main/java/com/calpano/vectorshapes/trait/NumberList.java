package com.calpano.vectorshapes.trait;

import java.util.ArrayList;
import java.util.List;

/** Boxes numbers. */
final class NumberList {

    private NumberList() {
    }

    static List<Double> of(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return list;
    }
}
