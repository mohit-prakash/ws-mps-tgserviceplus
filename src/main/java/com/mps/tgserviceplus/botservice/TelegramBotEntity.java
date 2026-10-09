package com.mps.tgserviceplus.botservice;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "telegram_bot")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"chatBots", "botToken"})
public class TelegramBotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /* ---------- Bot Fields ---------- */

    @Column(name = "bot_name", nullable = false)
    private String botName;

    @Column(name = "bot_username")
    private String botUsername;

    @Column(name = "bot_token", nullable = false)
    private String botToken;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "description")
    private String description;

    /* ---------- Relationships ---------- */

    @OneToMany(
            mappedBy = "bot",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<TelegramChatBotEntity> chatBots;

    /* ---------- Audit Fields ---------- */

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "bot_token_hash", unique = true, length = 64)
    private String botTokenHash;

    /* ---------- Lifecycle ---------- */

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.createdBy = "ws_mps_tgserviceplus";
        this.updatedBy = "ws_mps_tgserviceplus";
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = "ws_mps_tgserviceplus";
    }
}