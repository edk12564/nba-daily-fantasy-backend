package com.picknroll.demo.services;

import com.picknroll.demo.models.dtos.NotificationOptIn;
import com.picknroll.demo.models.dtos.NotificationOptInResponse;
import com.picknroll.demo.repositories.NotificationOptInRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationOptInServices {

    private final NotificationOptInRepository repository;

    public NotificationOptInServices(NotificationOptInRepository repository) {
        this.repository = repository;
    }

    public NotificationOptInResponse getStatus(String discordPlayerId) {
        return repository.findOptIn(discordPlayerId)
                .map(this::toResponse)
                .orElse(NotificationOptInResponse.builder()
                        .enabled(false)
                        .lastDmError(null)
                        .build());
    }

    @Transactional
    public NotificationOptInResponse setEnabled(String discordPlayerId, boolean enabled) {
        if (enabled) {
            repository.upsertEnabled(discordPlayerId);
        } else {
            repository.deleteOptIn(discordPlayerId);
        }
        return getStatus(discordPlayerId);
    }

    private NotificationOptInResponse toResponse(NotificationOptIn row) {
        return NotificationOptInResponse.builder()
                .enabled(true)
                .lastDmError(row.getLastDmError())
                .build();
    }
}
