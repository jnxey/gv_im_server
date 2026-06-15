package com.gvchat.im.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonValue;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum ChatType {
    PRIVATE("private"),
    GROUP("group"),
    ;

    private final String value;

    ChatType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ChatType fromValue(String v) {
        for (ChatType e : values()) {
            if (e.value.equals(v)) return e;
        }
        throw new IllegalArgumentException("Unknown ChatType: " + v);
    }
}
