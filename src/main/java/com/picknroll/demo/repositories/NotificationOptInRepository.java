package com.picknroll.demo.repositories;

import com.picknroll.demo.models.dtos.NotificationOptIn;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface NotificationOptInRepository extends CrudRepository<NotificationOptIn, String> {

    @Query("""
            SELECT discord_player_id, enabled_at, last_dm_error
            FROM notification_opt_in
            WHERE discord_player_id = :discordPlayerId
            """)
    Optional<NotificationOptIn> findOptIn(String discordPlayerId);

    @Modifying
    @Transactional
    @Query("""
            INSERT INTO notification_opt_in (discord_player_id, enabled_at, last_dm_error)
            VALUES (:discordPlayerId, now(), NULL)
            ON CONFLICT (discord_player_id) DO UPDATE
              SET enabled_at = now(),
                  last_dm_error = NULL
            """)
    void upsertEnabled(String discordPlayerId);

    @Modifying
    @Transactional
    @Query("""
            DELETE FROM notification_opt_in
            WHERE discord_player_id = :discordPlayerId
            """)
    void deleteOptIn(String discordPlayerId);
}
