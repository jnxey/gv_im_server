package com.gvchat.im.domain.jpa;

import jakarta.persistence.AttributeConverter;
import java.lang.reflect.Method;

/**
 * Generic JPA converter for enums that expose {@code getValue()} matching MySQL lowercase enum values.
 */
public abstract class StringValueEnumConverter<E extends Enum<E>> implements AttributeConverter<E, String> {
    private final Class<E> enumType;

    protected StringValueEnumConverter(Class<E> enumType) {
        this.enumType = enumType;
    }

    @Override
    public String convertToDatabaseColumn(E attribute) {
        if (attribute == null) {
            return null;
        }
        return invokeValue(attribute);
    }

    @Override
    public E convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        for (E constant : enumType.getEnumConstants()) {
            if (invokeValue(constant).equals(dbData)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Unknown " + enumType.getSimpleName() + ": " + dbData);
    }

    private static String invokeValue(Enum<?> e) {
        try {
            Method m = e.getClass().getMethod("getValue");
            return String.valueOf(m.invoke(e));
        } catch (ReflectiveOperationException ex) {
            return e.name().toLowerCase();
        }
    }
}
