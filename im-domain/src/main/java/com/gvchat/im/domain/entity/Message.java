package com.gvchat.im.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.gvchat.im.domain.jpa.ChatTypeConverter;
import com.gvchat.im.domain.jpa.MsgStatusConverter;
import com.gvchat.im.domain.jpa.MsgTypeConverter;

@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "msg_id", nullable = false, unique = true, length = 64)
    private String msgId;
    @Column(name = "from_user_id", nullable = false)
    private Long fromUserId;
    @Column(name = "to_id", nullable = false, length = 64)
    private String toId;
    @Convert(converter = ChatTypeConverter.class)
    private com.gvchat.im.common.enums.ChatType chatType;
    @Convert(converter = MsgTypeConverter.class)
    private com.gvchat.im.common.enums.MsgType msgType;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    @Column(name = "client_msg_id", length = 128)
    private String clientMsgId;
    @Column(name = "reply_msg_id", length = 64)
    private String replyMsgId;
    @Column(name = "at_users", columnDefinition = "json")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    private java.util.List<String> atUsers;
    @Convert(converter = MsgStatusConverter.class)
    private com.gvchat.im.common.enums.MsgStatus status;
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
}
