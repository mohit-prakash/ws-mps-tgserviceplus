package com.mps.tgserviceplus.batchupdate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TelegramMediaRepository extends JpaRepository<TelegramMediaEntity, Long> {

    // Fetch all media of a message
    List<TelegramMediaEntity> findByMessage(TelegramMessageEntity message);

    // Fetch single media by media id
    Optional<TelegramMediaEntity> findById(Long mediaId);

    // Fetch media by friendly_name (use chat_id must internally)
    List<TelegramMediaEntity> findByFriendlyName(String friendlyName);
}