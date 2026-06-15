package com.gvchat.im.domain.port;

public interface TokenProvider {
    String createAccessToken(long userId, String username);
}
