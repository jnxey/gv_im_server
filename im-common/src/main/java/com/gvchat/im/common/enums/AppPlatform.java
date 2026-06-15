package com.gvchat.im.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonValue;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum AppPlatform {
    ANDROID("android"),
    IOS("ios"),
    WINDOWS("windows"),
    MACOS("macos"),
    LINUX("linux"),
    WEB("web"),
    ;

    private final String value;

    AppPlatform(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static AppPlatform fromValue(String v) {
        for (AppPlatform e : values()) {
            if (e.value.equals(v)) return e;
        }
        throw new IllegalArgumentException("Unknown AppPlatform: " + v);
    }
}
