# Temporary helper - sections to inject into gen_all.py
SECTIONS = r'''
def gen_entity(cls: str, table: str, fields: str, extra_imports: list[str] | None = None) -> None:
    imports = [
        "com.fasterxml.jackson.databind.PropertyNamingStrategies",
        "com.fasterxml.jackson.databind.annotation.JsonNaming",
        "jakarta.persistence.Column",
        "jakarta.persistence.Entity",
        "jakarta.persistence.GeneratedValue",
        "jakarta.persistence.GenerationType",
        "jakarta.persistence.Id",
        "jakarta.persistence.Table",
        "lombok.AllArgsConstructor",
        "lombok.Builder",
        "lombok.Getter",
        "lombok.NoArgsConstructor",
        "lombok.Setter",
    ] + (extra_imports or [])
    body = f"""@Entity
@Table(name = "{table}")
{snake_json()}
{lombok_data()}
public class {cls} {{
{fields}
}}"""
    java("im-domain", ("domain", "entity"), cls, imports, body)


def gen_repo(entity: str, id_type: str = "Long") -> None:
    java("im-domain", ("domain", "repository"), f"{entity}Repository", [
        f"com.gvchat.im.domain.entity.{entity}",
        "org.springframework.data.jpa.repository.JpaRepository",
        "org.springframework.stereotype.Repository",
    ], f"""@Repository
public interface {entity}Repository extends JpaRepository<{entity}, {id_type}> {{
}}""")


def gen_entities() -> None:
    ts = "    @Column(name = \"created_at\")\n    private java.time.LocalDateTime createdAt;"
    tu = "    @Column(name = \"updated_at\")\n    private java.time.LocalDateTime updatedAt;"
    gen_entity("User", "users", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 64)
    private String username;
    @Column(nullable = false, length = 128)
    private String nickname;
    @Column(length = 512)
    private String avatar;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(nullable = false, length = 256)
    private String password;
    @Column(length = 256)
    private String email;
    @Column(length = 32)
    private String phone;
    @Column(nullable = false, length = 512)
    private String signature;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.UserStatus status;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.UserRole role;
{ts}
{tu}""", ["com.gvchat.im.common.enums.UserRole", "com.gvchat.im.common.enums.UserStatus"])

    gen_entity("Friend", "friends", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"user_id\", nullable = false)
    private Long userId;
    @Column(name = \"friend_id\", nullable = false)
    private Long friendId;
    @Column(nullable = false, length = 128)
    private String remark;
    @Column(name = \"group_name\", nullable = false, length = 64)
    private String groupName;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.FriendStatus status;
    @Column(name = \"created_at\")
    private java.time.LocalDateTime createdAt;""")

    gen_entity("FriendRequest", "friend_requests", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"from_user_id\", nullable = false)
    private Long fromUserId;
    @Column(name = \"to_user_id\", nullable = false)
    private Long toUserId;
    @Column(nullable = false, length = 256)
    private String message;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.FriendRequestStatus status;
{ts}
{tu}""")

    gen_entity("Group", "`groups`", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 128)
    private String name;
    @Column(length = 512)
    private String avatar;
    @Column(name = \"owner_id\", nullable = false)
    private Long ownerId;
    @Column(columnDefinition = \"TEXT\")
    private String announcement;
    @Column(name = \"max_members\")
    private Integer maxMembers;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.GroupStatus status;
{ts}
{tu}""")

    gen_entity("GroupMember", "group_members", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"group_id\", nullable = false)
    private Long groupId;
    @Column(name = \"user_id\", nullable = false)
    private Long userId;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.GroupRole role;
    @Column(nullable = false, length = 128)
    private String nickname;
    @Column(name = \"is_muted\")
    private Boolean muted;
    @Column(name = \"muted_until\")
    private java.time.LocalDateTime mutedUntil;
    @Column(name = \"joined_at\")
    private java.time.LocalDateTime joinedAt;""")

    gen_entity("Message", "messages", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"msg_id\", nullable = false, unique = true, length = 64)
    private String msgId;
    @Column(name = \"from_user_id\", nullable = false)
    private Long fromUserId;
    @Column(name = \"to_id\", nullable = false, length = 64)
    private String toId;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.ChatType chatType;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.MsgType msgType;
    @Column(nullable = false, columnDefinition = \"TEXT\")
    private String content;
    @Column(name = \"client_msg_id\", length = 128)
    private String clientMsgId;
    @Column(name = \"reply_msg_id\", length = 64)
    private String replyMsgId;
    @Column(name = \"at_users\", columnDefinition = \"json\")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    private java.util.List<String> atUsers;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.MsgStatus status;
    @Column(name = \"created_at\")
    private java.time.LocalDateTime createdAt;""", ["org.hibernate.annotations.JdbcTypeCode", "org.hibernate.type.SqlTypes"])

    gen_entity("MessageReadStatus", "message_read_status", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"msg_id\", nullable = false, length = 64)
    private String msgId;
    @Column(name = \"user_id\", nullable = false)
    private Long userId;
    @Column(name = \"read_at\")
    private java.time.LocalDateTime readAt;""")

    gen_entity("PointAccount", "point_accounts", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"user_id\", nullable = false, unique = true)
    private Long userId;
    @Column(nullable = false)
    private Integer balance;
{ts}
{tu}""")

    gen_entity("PointLedger", "point_ledger", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"user_id\", nullable = false)
    private Long userId;
    @Column(name = \"entry_type\")
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.PointEntryType entryType;
    @Column(nullable = false)
    private Integer amount;
    @Column(name = \"balance_after\", nullable = false)
    private Integer balanceAfter;
    @Column(nullable = false, length = 512)
    private String reason;
    @Column(name = \"created_at\")
    private java.time.LocalDateTime createdAt;""")

    gen_entity("DeviceToken", "device_tokens", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = \"user_id\", nullable = false)
    private Long userId;
    @Column(nullable = false, length = 512)
    private String token;
    @Column(name = \"push_provider\")
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.PushProvider pushProvider;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.ClientPlatform platform;
    @Column(name = \"device_id\", length = 128)
    private String deviceId;
    @Column(nullable = false)
    private Boolean enabled;
{ts}
{tu}""")

    gen_entity("AppRelease", "app_releases", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.AppPlatform platform;
    @Column(name = \"version_name\", nullable = false, length = 32)
    private String versionName;
    @Column(name = \"version_code\", nullable = false)
    private Integer versionCode;
    @Column(name = \"min_supported_version_code\")
    private Integer minSupportedVersionCode;
    @Column(name = \"force_update\")
    private Boolean forceUpdate;
    @Column(name = \"download_url\", length = 1024)
    private String downloadUrl;
    @Column(name = \"store_url\", length = 1024)
    private String storeUrl;
    @Column(name = \"release_notes\", nullable = false, columnDefinition = \"TEXT\")
    private String releaseNotes;
    @Column(nullable = false)
    private Boolean published;
    @Column(name = \"published_at\")
    private java.time.LocalDateTime publishedAt;
{ts}
{tu}""")

    gen_entity("Report", "reports", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"reporter_id\", nullable = false)
    private Long reporterId;
    @Column(name = \"target_id\", nullable = false)
    private Long targetId;
    @Column(nullable = false, length = 128)
    private String reason;
    @Column(columnDefinition = \"TEXT\")
    private String description;
    @Column(columnDefinition = \"TEXT\")
    private String evidence;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.ReportStatus status;
    @Column(name = \"handled_by\")
    private Long handledBy;
    @Column(name = \"handle_remark\", length = 512)
    private String handleRemark;
    @Column(name = \"handled_at\")
    private java.time.LocalDateTime handledAt;
{ts}
{tu}""")

    gen_entity("SensitiveWord", "sensitive_words", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 256)
    private String word;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.SensitiveWordCategory category;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.SensitiveWordLevel level;
    @Column(nullable = false)
    private Boolean enabled;
{ts}
{tu}""")

    gen_entity("Violation", "violations", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = \"user_id\", nullable = false)
    private Long userId;
    @Column(nullable = false, length = 256)
    private String reason;
    @Column(columnDefinition = \"TEXT\")
    private String content;
    @Column(name = \"msg_id\", length = 64)
    private String msgId;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.ViolationAction action;
    @Column(length = 512)
    private String remark;
    @Column(name = \"created_at\")
    private java.time.LocalDateTime createdAt;""")

    gen_entity("SystemConfig", "system_configs", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = \"config_key\", nullable = false, unique = true, length = 128)
    private String configKey;
    @Column(name = \"config_value\", nullable = false, columnDefinition = \"TEXT\")
    private String configValue;
    @Column(name = \"config_group\", nullable = false, length = 64)
    private String configGroup;
    @Column(nullable = false, length = 256)
    private String description;
{ts}
{tu}""")

    gen_entity("UserSticker", "user_stickers", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = \"user_id\", nullable = false)
    private Long userId;
    @Column(nullable = false, length = 500)
    private String url;
    @Column(length = 500)
    private String thumbnail;
    @Column(name = \"sort_order\")
    private Integer sortOrder;
    @Column(name = \"created_at\")
    private java.time.LocalDateTime createdAt;""")

    gen_entity("MiniappServiceType", "miniapp_service_types", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, length = 64)
    private String name;
    @Column(name = \"sort_order\")
    private Integer sortOrder;
{ts}
{tu}""")

    gen_entity("MiniappServiceItem", "miniapp_services", f"""    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = \"type_id\", nullable = false)
    private Integer typeId;
    @Column(nullable = false, length = 128)
    private String name;
    @Column(nullable = false, length = 1024)
    private String link;
    @Column(nullable = false, length = 2000)
    private String introduction;
    @Column(length = 512)
    private String icon;
    @Column(nullable = false)
    private Integer status;
    @Column(name = \"is_top\")
    private Integer isTop;
    @Column(name = \"sort_order\")
    private Integer sortOrder;
{ts}
{tu}""")

    for e, idt in [
        ("User", "Long"), ("Friend", "Long"), ("FriendRequest", "Long"), ("Group", "Long"),
        ("GroupMember", "Long"), ("Message", "Long"), ("MessageReadStatus", "Long"),
        ("PointAccount", "Long"), ("PointLedger", "Long"), ("DeviceToken", "Integer"),
        ("AppRelease", "Integer"), ("Report", "Long"), ("SensitiveWord", "Long"),
        ("Violation", "Long"), ("SystemConfig", "Integer"), ("UserSticker", "Integer"),
        ("MiniappServiceType", "Integer"), ("MiniappServiceItem", "Integer"),
    ]:
        gen_repo(e, idt)


def gen_domain_config() -> None:
    java("im-domain", ("domain", "config"), "DomainConfig", [
        "org.springframework.boot.autoconfigure.domain.EntityScan",
        "org.springframework.context.annotation.Configuration",
        "org.springframework.data.jpa.repository.config.EnableJpaRepositories",
    ], """@Configuration
@EnableJpaRepositories(basePackages = "com.gvchat.im.domain.repository")
@EntityScan(basePackages = "com.gvchat.im.domain.entity")
public class DomainConfig {
}""")
'''

print(len(SECTIONS.splitlines()))
