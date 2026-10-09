package com.mps.tgserviceplus.chat;

import com.mps.tgserviceplus.botservice.TelegramChatBotEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "telegram_chat")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"chatBots"})
public class TelegramChatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /* ---------- Telegram Fields ---------- */

    @Column(name = "chat_name", nullable = false, unique = true)
    private String chatName;

    @Column(name = "chat_id", nullable = false, unique = true)
    private Long chatId;

    @Column(name = "chat_type")
    private String chatType;

    @Column(name = "username")
    private String username;

    /* ---------- Relationships ---------- */

    @OneToMany(
            mappedBy = "chat",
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