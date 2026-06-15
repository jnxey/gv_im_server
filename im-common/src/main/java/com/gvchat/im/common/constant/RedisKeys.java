package com.gvchat.im.common.constant;

public final class RedisKeys {
    private RedisKeys() {}
    public static final String ONLINE_SET = "im:online";
    public static final String USER_SOCKETS = "im:user:sockets:";
    public static final String SOCKET_USER = "im:socket:user:";
    public static final String UNREAD_COUNT = "im:unread:";
    public static final String MSG_DEDUP = "im:msg:dedup:";
    public static final String USER_LAST_SEQ = "im:user:last_seq:";
    public static final String WS_BROADCAST = "im:ws:broadcast";
}
