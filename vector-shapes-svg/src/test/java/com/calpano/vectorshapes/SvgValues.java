package com.calpano.vectorshapes;

import com.calpano.vectorshapes.attribute.SvgAttribute;
import com.calpano.vectorshapes.attribute.SvgAttributes;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The attributes of the catalog with the Java types of their values, which the reports name. */
final class SvgValues {

    /** An attribute of the catalog, and the Java type of its values. */
    record Typed(String constant, SvgAttribute<?> attribute, Type type) {

        /** The type's simple name, for reports. */
        String typeName() {
            if (type instanceof ParameterizedType list) {
                return "List of " + ((Class<?>) list.getActualTypeArguments()[0]).getSimpleName();
            }
            return isKeyword() ? "keyword" : ((Class<?>) type).getSimpleName();
        }

        boolean isKeyword() {
            return type instanceof Class<?> c && c.isEnum();
        }
    }

    /** By attribute of {@link SvgAttributes}. */
    private static final Map<SvgAttribute<?>, Typed> BY_ATTRIBUTE = new HashMap<>();

    static {
        try {
            for (Field field : SvgAttributes.class.getFields()) {
                if (field.getType() == SvgAttribute.class) {
                    Type type = ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
                    Typed typed = new Typed(field.getName(), (SvgAttribute<?>) field.get(null), type);
                    BY_ATTRIBUTE.put(typed.attribute(), typed);
                }
            }
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    private SvgValues() {
    }

    /** The attribute of the catalog that an element of this tag uses under this name, or null if it has none. */
    static Typed typed(String tag, String name) {
        SvgAttribute<?> attribute = SvgAttributes.of(tag, name);
        return attribute == null ? null : BY_ATTRIBUTE.get(attribute);
    }
}
