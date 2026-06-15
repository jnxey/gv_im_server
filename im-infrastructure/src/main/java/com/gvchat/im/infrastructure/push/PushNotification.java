package com.gvchat.im.infrastructure.push;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushNotification {
    private String title;
    private String body;
    private Map<String, String> data;
}
