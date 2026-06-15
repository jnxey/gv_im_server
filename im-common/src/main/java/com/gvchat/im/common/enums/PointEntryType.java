package com.gvchat.im.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonValue;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum PointEntryType {
    CREDIT("credit"),
    DEBIT("debit"),
    ;

    private final String value;

    PointEntryType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static PointEntryType fromValue(String v) {
        for (PointEntryType e : values()) {
            if (e.value.equals(v)) return e;
        }
        throw new IllegalArgumentException("Unknown PointEntryType: " + v);
    }
}
