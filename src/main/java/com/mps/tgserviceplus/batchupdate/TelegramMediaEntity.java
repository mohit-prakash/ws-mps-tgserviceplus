package com.mps.tgserviceplus.batchupdate;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "telegram_media")
@Data
public class TelegramMediaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long telegramMediaId; // PK for media

    /** FK → telegram_message.id */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id", nullable = false)
    private TelegramMessageEntity message;

    @Column(name = "file_id", length = 255)
    private String fileId;

    @Column(name = "file_unique_id", length = 255)
    private String fileUniqueId;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "friendly_name", length = 255)
    private String friendlyName;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "media_type", nullable = false, length = 20)
    private String mediaType;

    private Integer duration;
    private Integer width;
    private Integer height;

    @Column(name = "thumbnail_path", length = 500)
    private String thumbnailPath;

    @Column(name = "local_path", length = 500)
    private String localPath;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    /* ---------- lifecycle ---------- */
    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}