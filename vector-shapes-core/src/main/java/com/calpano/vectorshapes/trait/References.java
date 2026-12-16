package com.calpano.vectorshapes.trait;

/** References to elements by id. */
final class References {

    private References() {
    }

    /**
     * The local IRI for an id.
     *
     * @throws IllegalStateException if the id is null
     */
    static String iri(String id) throws IllegalStateException {
        if (id == null) {
            throw new IllegalStateException("only an element with an id can be referred to");
        }
        return "#" + id;
    }

    /**
     * The reference to an id as properties have it.
     *
     * @throws IllegalStateException if the id is null
     */
    static String url(String id) throws IllegalStateException {
        return "url(" + iri(id) + ")";
    }

    /**
     * The name of a filter primitive's result.
     *
     * @throws IllegalStateException if it is null
     */
    static String result(String name) throws IllegalStateException {
        if (name == null) {
            throw new IllegalStateException("only a filter primitive with a result can be an input");
        }
        return name;
    }
}
